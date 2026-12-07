package com.foodplatform.restaurant_service.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderCreatedEvent(String eventId, Long orderId, Long customerId,
                                Long restaurantId, List<Line> items) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Line(Long menuItemId, Integer quantity) {
    }
}