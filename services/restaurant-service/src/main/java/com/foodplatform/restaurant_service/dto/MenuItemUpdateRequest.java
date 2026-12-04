package com.foodplatform.restaurant_service.dto;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public record MenuItemUpdateRequest(
        @DecimalMin(value = "0.01", message = "Price must be positive") BigDecimal price,
        Boolean available) {
}