package com.foodplatform.order_service.client;

import java.math.BigDecimal;

public record MenuItemDto(Long id, Long restaurantId, String name, BigDecimal price, Boolean available) {
}
