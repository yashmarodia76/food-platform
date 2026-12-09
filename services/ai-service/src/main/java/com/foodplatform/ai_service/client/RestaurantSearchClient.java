package com.foodplatform.ai_service.client;

import com.foodplatform.ai_service.dto.MenuSearchResult;
import com.foodplatform.ai_service.dto.SearchFilters;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

@Component
public class RestaurantSearchClient {

    private final RestClient restClient;
    private final String baseUrl;

    public RestaurantSearchClient(@Value("${restaurant-service.base-url}") String baseUrl,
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

    public List<MenuSearchResult> search(SearchFilters f) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl)
                .path("/api/menu-items/search");
        if (f.veg() != null) builder.queryParam("veg", f.veg());
        if (f.maxPrice() != null) builder.queryParam("maxPrice", f.maxPrice());
        if (f.spiceLevel() != null) builder.queryParam("spiceLevel", f.spiceLevel());
        if (f.cuisine() != null) builder.queryParam("cuisine", f.cuisine());
        if (f.city() != null) builder.queryParam("city", f.city());
        if (f.keyword() != null) builder.queryParam("keyword", f.keyword());
        URI uri = builder.build().encode().toUri();

        MenuSearchResult[] results = restClient.get().uri(uri).retrieve()
                .body(MenuSearchResult[].class);
        return results == null ? List.of() : Arrays.asList(results);
    }
}