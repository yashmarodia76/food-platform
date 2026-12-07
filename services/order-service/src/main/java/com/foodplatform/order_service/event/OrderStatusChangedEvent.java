package com.foodplatform.order_service.event;

import java.time.LocalDateTime;

public record OrderStatusChangedEvent(String eventId, Long orderId, Long customerId,
                                      Long restaurantId, String oldStatus, String newStatus,
                                      LocalDateTime occurredAt) {
}