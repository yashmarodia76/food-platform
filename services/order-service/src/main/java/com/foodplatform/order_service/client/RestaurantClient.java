package com.foodplatform.order_service.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class RestaurantClient {
    private final RestClient restaurantRestClient;

    /** Returns the menu item, or null if restaurant-service answers 404. */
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
}

