package com.foodplatform.order_service.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderCreatedEvent(String eventId, Long orderId, Long customerId,
                                Long restaurantId, BigDecimal total,
                                LocalDateTime occurredAt, List<Line> items) {

    public record Line(Long menuItemId, Integer quantity) {
    }
}