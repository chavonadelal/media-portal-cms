package ru.mediaportal.cms.service;

import org.junit.jupiter.api.Test;
import ru.mediaportal.cms.dto.EpisodeRequest;
import ru.mediaportal.cms.dto.EpisodeResponse;
import ru.mediaportal.cms.dto.PodcastRequest;
import ru.mediaportal.cms.model.Podcast;
import ru.mediaportal.cms.repository.PodcastRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PodcastServiceTest {
    private final PodcastRepository repository = mock(PodcastRepository.class);
    private final PodcastService service = new PodcastService(repository);
    private final EpisodeRequest first = episode(1, "Начало");
    private final EpisodeRequest second = episode(2, "Продолжение");

    @Test
    void rejectsDuplicateNumbersBeforeSaving() {
        var duplicate = new PodcastRequest("Сезон", List.of(first, episode(1, "Дубль")));
        assertThatThrownBy(() -> service.create(duplicate))
                .isInstanceOf(DuplicateEpisodeException.class).hasMessageContaining("1");
        verifyNoInteractions(repository);
    }

    @Test
    void sortsEpisodesByNumber() {
        when(repository.save(any(Podcast.class))).thenAnswer(call -> call.getArgument(0));
        var response = service.create(new PodcastRequest("Сезон", List.of(second, first)));
        assertThat(response.episodes()).extracting(EpisodeResponse::number).containsExactly(1, 2);
    }

    @Test
    void updatesRetainedEpisodesAndRemovesOmittedOnes() {
        var podcast = new Podcast();
        when(repository.findById(8L)).thenReturn(Optional.of(podcast));
        service.update(8, new PodcastRequest("Сезон", List.of(first, second)));
        var retained = podcast.getEpisodes().get(1);

        var changes = List.of(episode(2, "Новая запись"), episode(3, "Конец"));
        var result = service.update(8, new PodcastRequest("Весь сезон", changes));

        assertThat(result.title()).isEqualTo("Весь сезон");
        assertThat(podcast.getEpisodes().getFirst()).isSameAs(retained);
        assertThat(result.episodes()).extracting(EpisodeResponse::title).containsExactly("Новая запись", "Конец");
    }

    private EpisodeRequest episode(int number, String title) {
        return new EpisodeRequest(number, title, "https://example.org/" + number + ".mp3", 120);
    }
}
