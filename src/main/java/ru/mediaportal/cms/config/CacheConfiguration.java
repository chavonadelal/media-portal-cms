package ru.mediaportal.cms.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import ru.mediaportal.cms.dto.ArticleResponse;
import ru.mediaportal.cms.dto.PodcastResponse;
import ru.mediaportal.cms.dto.VideoResponse;
import ru.mediaportal.cms.model.ContentType;
import ru.mediaportal.cms.service.ContentService;

import java.time.Duration;
import java.util.List;

@Configuration
@EnableCaching
public class CacheConfiguration {
    @Bean
    RedisCacheManager cacheManager(RedisConnectionFactory connection, ObjectMapper mapper) {
        return RedisCacheManager.builder(connection)
                .withCacheConfiguration(ContentType.ARTICLE.name(), cacheFor(mapper, ArticleResponse.class))
                .withCacheConfiguration(ContentType.VIDEO.name(), cacheFor(mapper, VideoResponse.class))
                .withCacheConfiguration(ContentType.PODCAST.name(), cacheFor(mapper, PodcastResponse.class))
                .transactionAware()
                .build();
    }

    private RedisCacheConfiguration cacheFor(ObjectMapper mapper, Class<?> type) {
        var serializer = new Jackson2JsonRedisSerializer<>(mapper, type);
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .disableCachingNullValues()
                .serializeValuesWith(SerializationPair.fromSerializer(serializer));
    }

    @Bean
    CacheResolver contentCaches(RedisCacheManager manager) {
        return context -> {
            var service = (ContentService<?, ?, ?>) context.getTarget();
            return List.of(manager.getCache(service.getType().name()));
        };
    }
}
