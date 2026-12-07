package com.foodplatform.restaurant_service.event;

public record OrderDecisionEvent(String eventId, Long orderId, String decision, String reason) {
}