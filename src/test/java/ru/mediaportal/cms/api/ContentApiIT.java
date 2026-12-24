package ru.mediaportal.cms.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.http.MediaType.TEXT_PLAIN;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ContentApiIT {
    private static final String ARTICLE = """
            {"title":"Интервью","text":"Текст статьи","author":"Анна","publicationDate":"2026-03-20"}
            """;
    private static final String VIDEO = """
            {"title":"Студия","url":"https://example.org/studio.mp4","durationSeconds":180}
            """;
    private static final String PODCAST = """
            {"title":"Подкаст","episodes":[
              {"number":1,"title":"Начало","audioUrl":"https://example.org/1.mp3","durationSeconds":120},
              {"number":2,"title":"Часть 2","audioUrl":"https://example.org/2.mp3","durationSeconds":240}]}
            """;
    private static final String EDITED_PODCAST = """
            {"title":"Сезон","episodes":[
              {"number":2,"title":"Новая версия","audioUrl":"https://example.org/new.mp3","durationSeconds":55},
              {"number":3,"title":"Финал","audioUrl":"https://example.org/3.mp3","durationSeconds":145}]}
            """;

    private final MockMvc mvc;
    private final ObjectMapper mapper;
    private final StringRedisTemplate redis;
    private final JdbcTemplate db;

    @Autowired
    ContentApiIT(MockMvc mvc, ObjectMapper mapper, StringRedisTemplate redis, JdbcTemplate db) {
        this.mvc = mvc;
        this.mapper = mapper;
        this.redis = redis;
        this.db = db;
    }

    @BeforeEach
    void resetRanking() {
        redis.delete(List.of("views:ranking", "views:events"));
    }

    static Stream<Arguments> contentTypes() {
        return Stream.of(
                Arguments.of("/api/articles", "ARTICLE", ARTICLE, ARTICLE.replace("Интервью", "Беседа")),
                Arguments.of("/api/videos", "VIDEO", VIDEO, VIDEO.replace("180", "210")),
                Arguments.of("/api/podcasts", "PODCAST", PODCAST, EDITED_PODCAST));
    }

    @ParameterizedTest(name = "{1} CRUD")
    @MethodSource("contentTypes")
    void crudCacheAndViews(String base, String type, String initial, String replacement) throws Exception {
        long id = create(base, initial);
        String url = base + "/" + id;
        String key = type + "::" + id;
        ObjectNode expected = withId(initial, id);

        assertThat(json(mvc.perform(get(base)).andExpect(status().isOk()))).contains(expected);
        mvc.perform(get("/api/popular")).andExpect(jsonPath("$").isEmpty());
        assertThat(json(mvc.perform(get(url)).andExpect(status().isOk()))).isEqualTo(expected);
        assertThat(redis.getExpire(key)).isBetween(1L, 600L);
        assertThat(json(mvc.perform(get(url)).andExpect(status().isOk()))).isEqualTo(expected);
        mvc.perform(get("/api/popular")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].views").value(2))
                .andExpect(jsonPath("$[0].type").value(type))
                .andExpect(jsonPath("$[0].id").value(id));

        var updated = json(mvc.perform(put(url).contentType(APPLICATION_JSON).content(replacement))
                .andExpect(status().isOk()));
        assertThat(updated).isEqualTo(withId(replacement, id));
        assertThat(redis.hasKey(key)).isFalse();
        assertThat(json(mvc.perform(get(url)).andExpect(status().isOk()))).isEqualTo(updated);

        mvc.perform(delete(url)).andExpect(status().isNoContent()).andExpect(content().string(""));
        assertThat(redis.hasKey(key)).isFalse();
        mvc.perform(get("/api/popular")).andExpect(jsonPath("$").isEmpty());
        expectError(mvc.perform(get(url)), 404, url);
        expectError(mvc.perform(put(url).contentType(APPLICATION_JSON).content(initial)), 404, url);
        expectError(mvc.perform(delete(url)), 404, url);
        mvc.perform(get("/api/popular")).andExpect(jsonPath("$").isEmpty());
        if (type.equals("PODCAST")) {
            assertThat(db.queryForObject("SELECT count(*) FROM episodes WHERE podcast_id = ?", Long.class, id))
                    .isZero();
        }
    }

    @Test
    void episodeNumbersAreUniqueOnlyInsideTheirPodcast() throws Exception {
        String base = "/api/podcasts";
        long first = create(base, PODCAST);
        long second = create(base, PODCAST);
        mvc.perform(delete(base + "/" + first)).andExpect(status().isNoContent());
        assertThat(json(mvc.perform(get(base + "/" + second)).andExpect(status().isOk())))
                .isEqualTo(withId(PODCAST, second));
        mvc.perform(delete(base + "/" + second)).andExpect(status().isNoContent());
    }

    @Test
    void servesCachedArticleUntilApiUpdateEvictsIt() throws Exception {
        String base = "/api/articles";
        long id = create(base, ARTICLE);
        String url = base + "/" + id;
        var firstRead = json(mvc.perform(get(url)).andExpect(status().isOk()));

        // Меняем тестовую строку в обход API, чтобы отличить ответ кеша от чтения из БД.
        db.update("UPDATE articles SET title = ? WHERE id = ?", "Временный заголовок", id);
        assertThat(json(mvc.perform(get(url)))).isEqualTo(firstRead);
        String replacement = ARTICLE.replace("Интервью", "Беседа");
        mvc.perform(put(url).contentType(APPLICATION_JSON).content(replacement)).andExpect(status().isOk());
        assertThat(json(mvc.perform(get(url)))).isEqualTo(withId(replacement, id));
        mvc.perform(delete(url)).andExpect(status().isNoContent());
    }

    @Test
    void rejectsDuplicateNumbersWithoutChangingPodcastAndAllowsEmptyList() throws Exception {
        String base = "/api/podcasts";
        long id = create(base, PODCAST);
        String url = base + "/" + id;
        var duplicate = PODCAST.replace("\"number\":2", "\"number\":1");
        expectError(mvc.perform(put(url).contentType(APPLICATION_JSON).content(duplicate)), 400, url)
                .andExpect(jsonPath("$.errors.episodes").isNotEmpty());
        assertThat(json(mvc.perform(get(url)))).isEqualTo(withId(PODCAST, id));
        mvc.perform(put(url).contentType(APPLICATION_JSON).content("""
                {"title":"Пустой","episodes":[]}
                """)).andExpect(status().isOk());
        mvc.perform(get(url)).andExpect(jsonPath("$.episodes").isEmpty());
        mvc.perform(delete(url)).andExpect(status().isNoContent());
    }

    static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("articles", ARTICLE.replace("Анна", "  "), "author"),
                Arguments.of("articles", ARTICLE.replace("Интервью", "x".repeat(256)), "title"),
                Arguments.of("articles", "{}", "publicationDate"),
                Arguments.of("videos", VIDEO.replace("https", "ftp"), "url"),
                Arguments.of("videos", VIDEO.replace("180", "0"), "durationSeconds"),
                Arguments.of("podcasts", "{}", "episodes"),
                Arguments.of("podcasts", PODCAST.replace("https://example.org/1.mp3", "bad"), "episodes[0].audioUrl"),
                Arguments.of("podcasts", PODCAST.replace("120", "-1"), "episodes[0].durationSeconds"),
                Arguments.of("podcasts", PODCAST.replace("\"number\":1", "\"number\":0"), "episodes[0].number"),
                Arguments.of("podcasts", PODCAST.replace("\"number\":2", "\"number\":1"), "episodes"));
    }

    @ParameterizedTest(name = "{0} • {2}")
    @MethodSource("invalidRequests")
    void reportsInvalidField(String resource, String payload, String field) throws Exception {
        String url = "/api/" + resource;
        var result = expectError(mvc.perform(post(url).contentType(APPLICATION_JSON).content(payload)), 400, url);
        assertThat(json(result).path("errors").path(field).asText()).isNotBlank();
    }

    @Test
    void rejectsMalformedJsonAndUnsupportedRequests() throws Exception {
        String url = "/api/articles";
        for (String invalid : List.of("{", ARTICLE.replace("03-20", "02-30"), ARTICLE.replace("text", "body"),
                ARTICLE.replace("\"Анна\"", "123"), ARTICLE.replace("\"2026-03-20\"", "[2026,3,20]"))) {
            expectError(mvc.perform(post(url).contentType(APPLICATION_JSON).content(invalid)), 400, url);
        }
        expectError(mvc.perform(post(url).contentType(TEXT_PLAIN).content(ARTICLE)), 415, url);
        expectError(mvc.perform(patch(url)), 405, url);
        expectError(mvc.perform(get("/api/missing")), 404, "/api/missing");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "abc"})
    void rejectsInvalidId(String invalid) throws Exception {
        String url = "/api/videos/" + invalid;
        expectError(mvc.perform(get(url)), 400, url);
    }

    @Test
    void updateReportsAllInvalidFields() throws Exception {
        String url = "/api/videos/1";
        expectError(mvc.perform(put(url).contentType(APPLICATION_JSON).content("{}")), 400, url)
                .andExpect(jsonPath("$.errors.title").isNotEmpty())
                .andExpect(jsonPath("$.errors.durationSeconds").isNotEmpty())
                .andExpect(jsonPath("$.errors.url").isNotEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2.5", "\"120\"", "true"})
    void durationMustBeAnInteger(String duration) throws Exception {
        String url = "/api/videos";
        expectError(mvc.perform(post(url).contentType(APPLICATION_JSON)
                .content(VIDEO.replace("180", duration))), 400, url);
    }

    @Test
    void rankingExpiresOldViewsAndReturnsOnlyTenHighestScores() throws Exception {
        var sorted = redis.opsForZSet();
        long now = System.currentTimeMillis();
        sorted.add("views:events", "ARTICLE:5|expired", now - 3_700_000);
        sorted.add("views:events", "ARTICLE:5|active", now - 60_000);
        sorted.add("views:ranking", "ARTICLE:5", 2);
        mvc.perform(get("/api/popular")).andExpect(jsonPath("$[0].views").value(1));
        sorted.add("views:events", "ARTICLE:5|active", now - 3_700_000);
        mvc.perform(get("/api/popular")).andExpect(jsonPath("$").isEmpty());
        for (int id = 1; id <= 11; id++) {
            sorted.add("views:ranking", "VIDEO:" + id, id);
        }
        mvc.perform(get("/api/popular"))
                .andExpect(jsonPath("$", hasSize(10)))
                .andExpect(jsonPath("$[0].id").value(11))
                .andExpect(jsonPath("$[9].views").value(2));
    }

    @Test
    void documentsTypedRequestsAndResponses() throws Exception {
        JsonNode docs = json(mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()));
        for (String type : List.of("Article", "Video", "Podcast")) {
            var path = docs.path("paths").path("/api/" + type.toLowerCase() + "s");
            assertThat(path.path("post").path("requestBody").toString()).contains(type + "Request");
            assertThat(path.path("post").path("responses").path("201").toString()).contains(type + "Response");
            assertThat(path.path("post").path("responses").path("201").path("content").has("application/json"))
                    .isTrue();
            assertThat(path.path("get").path("responses").path("200").toString()).contains(type + "Response");
        }
        assertThat(docs.path("paths").has("/api/popular")).isTrue();
    }

    private long create(String url, String request) throws Exception {
        var result = mvc.perform(post(url).contentType(APPLICATION_JSON).content(request))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber());
        var created = json(result);
        long id = created.path("id").asLong();
        result.andExpect(header().string("Location", endsWith(url + "/" + id)));
        assertThat(created).isEqualTo(withId(request, id));
        return id;
    }

    private ResultActions expectError(ResultActions result, int statusCode, String path) throws Exception {
        return result.andExpect(status().is(statusCode))
                .andExpect(jsonPath("$.status").value(statusCode))
                .andExpect(jsonPath("$.path").value(path))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.errors").isMap());
    }

    private JsonNode json(ResultActions result) throws Exception {
        return mapper.readTree(result.andReturn().getResponse().getContentAsByteArray());
    }

    private ObjectNode withId(String json, long id) throws Exception {
        return ((ObjectNode) mapper.readTree(json)).put("id", Math.toIntExact(id));
    }
}
