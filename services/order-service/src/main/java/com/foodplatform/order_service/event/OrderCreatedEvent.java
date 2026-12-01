package com.foodplatform.order_service.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderCreatedEvent(String eventId, Long orderId, Long customerId,
                                Long restaurantId, BigDecimal total,
                                LocalDateTime occurredAt) {
}
