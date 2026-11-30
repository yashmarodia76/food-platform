package com.foodplatform.order_service.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Component
@RequiredArgsConstructor
public class RestaurantClient {

    private final RestClient restaurantRestClient;

    /** Returns the menu item, or null if restaurant-service answers 404. */
    @Retry(name = "restaurant", fallbackMethod = "menuItemFallback")
    @CircuitBreaker(name = "restaurant")
    public MenuItemDto getMenuItem(Long menuItemId) {
        try {
            return restaurantRestClient.get()
                    .uri("/api/menu-items/{id}", menuItemId)
                    .retrieve()
                    .body(MenuItemDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }

    private MenuItemDto menuItemFallback(Long menuItemId, Exception e) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Restaurant service is unavailable, please try again later");
    }
}

