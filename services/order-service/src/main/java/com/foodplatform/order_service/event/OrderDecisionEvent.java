package com.foodplatform.order_service.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderDecisionEvent(String eventId, Long orderId, String decision, String reason) {
}