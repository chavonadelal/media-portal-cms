package ru.mediaportal.cms.service;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;
import ru.mediaportal.cms.dto.PopularContent;
import ru.mediaportal.cms.model.ContentType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PopularityService {
    private static final String RANKING = "views:ranking";
    private static final List<String> KEYS = List.of("views:events", RANKING);
    private static final RedisScript<List> SCRIPT =
            RedisScript.of(new ClassPathResource("redis/popularity.lua"), List.class);

    private final StringRedisTemplate redis;

    public PopularityService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public void recordView(ContentType type, long id) {
        redis.execute(SCRIPT, KEYS, "view", type + ":" + id, UUID.randomUUID().toString());
    }

    public void remove(ContentType type, long id) {
        redis.opsForZSet().remove(RANKING, type + ":" + id);
    }

    public List<PopularContent> topTen() {
        List<?> pairs = redis.execute(SCRIPT, KEYS, "top");
        List<PopularContent> result = new ArrayList<>();
        for (int i = 0; i < pairs.size(); i += 2) {
            String[] member = pairs.get(i).toString().split(":");
            result.add(new PopularContent(ContentType.valueOf(member[0]), Long.parseLong(member[1]),
                    Long.parseLong(pairs.get(i + 1).toString())));
        }
        return result;
    }
}
