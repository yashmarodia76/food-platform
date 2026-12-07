package com.foodplatform.notification_service.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderStatusChangedEvent(String eventId, Long orderId, Long customerId,
                                      Long restaurantId, String oldStatus, String newStatus) {
}