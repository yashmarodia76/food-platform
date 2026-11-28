package com.foodplatform.order_service.dto;

import com.foodplatform.order_service.entity.Order;

import java.math.BigDecimal;
import java.util.List;

public record OrderResponse(Long id, Long customerId, Long restaurantId, String status,
                            BigDecimal total, List<Line> items) {

    public record Line(Long menuItemId, String name, BigDecimal price, Integer quantity) {
    }

    public static OrderResponse from(Order o) {
        List<Line> lines = o.getItems().stream()
                .map(i -> new Line(i.getMenuItemId(), i.getName(), i.getPrice(), i.getQuantity()))
                .toList();
        return new OrderResponse(o.getId(), o.getCustomerId(), o.getRestaurantId(),
                o.getStatus().name(), o.getTotal(), lines);
    }
}
