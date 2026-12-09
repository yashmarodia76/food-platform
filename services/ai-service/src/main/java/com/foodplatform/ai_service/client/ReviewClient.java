package com.foodplatform.ai_service.client;

import com.foodplatform.ai_service.dto.ReviewDto;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

@Component
public class ReviewClient {

    private final RestClient restClient;
    private final String baseUrl;

    public ReviewClient(@Value("${review-service.base-url}") String baseUrl,
                        ObjectProvider<ObservationRegistry> observationRegistry) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .observationRegistry(observationRegistry.getIfAvailable(() -> ObservationRegistry.NOOP))
                .build();
        this.baseUrl = baseUrl;
    }

    public List<ReviewDto> getReviews(Long restaurantId) {
        ReviewDto[] reviews = restClient.get()
                .uri(baseUrl + "/api/restaurants/{id}/reviews", restaurantId)
                .retrieve()
                .body(ReviewDto[].class);
        return reviews == null ? List.of() : Arrays.asList(reviews);
    }
}