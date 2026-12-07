package com.foodplatform.ai_service.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ReviewSubmittedEvent(String eventId, Long restaurantId) {
}