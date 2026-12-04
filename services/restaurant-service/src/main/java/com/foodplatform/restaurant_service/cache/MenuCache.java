package com.foodplatform.restaurant_service.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MenuCache {

    private static final Duration TTL = Duration.ofMinutes(10);

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public <T> T get(String key, Class<T> type) {
        try {
            String json = redis.opsForValue().get(key);
            if (json == null) {
                log.info("cache MISS {}", key);
                return null;
            }
            log.info("cache HIT {}", key);
            return objectMapper.readValue(json, type);
        } catch (Exception e) {
            log.warn("cache read failed for {}: {}", key, e.getMessage());
            return null; // a cache problem must never break the request
        }
    }

    public void put(String key, Object value) {
        try {
            redis.opsForValue().set(key, objectMapper.writeValueAsString(value), TTL);
        } catch (Exception e) {
            log.warn("cache write failed for {}: {}", key, e.getMessage());
        }
    }

    public void evict(String... keys) {
        try {
            redis.delete(List.of(keys));
        } catch (Exception e) {
            log.warn("cache evict failed: {}", e.getMessage());
        }
    }
}