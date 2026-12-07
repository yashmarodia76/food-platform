package com.foodplatform.review_service.event;

import java.time.LocalDateTime;

public record ReviewSubmittedEvent(String eventId, Long reviewId, Long restaurantId,
                                   Long customerId, Integer rating,
                                   LocalDateTime occurredAt) {
}