package com.foodplatform.ai_service.cache;

import com.foodplatform.ai_service.dto.ReviewSummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class SummaryStore {

    private static final Duration TTL = Duration.ofHours(24);

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    private static String key(Long restaurantId) {
        return "summary:restaurant:" + restaurantId;
    }

    public ReviewSummary get(Long restaurantId) {
        try {
            String json = redis.opsForValue().get(key(restaurantId));
            return json == null ? null : objectMapper.readValue(json, ReviewSummary.class);
        } catch (Exception e) {
            log.warn("summary cache read failed: {}", e.getMessage());
            return null;
        }
    }

    public void put(Long restaurantId, ReviewSummary summary) {
        try {
            redis.opsForValue().set(key(restaurantId), objectMapper.writeValueAsString(summary), TTL);
        } catch (Exception e) {
            log.warn("summary cache write failed: {}", e.getMessage());
        }
    }
}