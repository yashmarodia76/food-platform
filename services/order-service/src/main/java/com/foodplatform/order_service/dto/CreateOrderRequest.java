package com.foodplatform.order_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
public record CreateOrderRequest (
    @NotNull Long customerId,
    @NotNull Long restaurantId,
    @NotEmpty @Valid List<Item> items) {

        public record Item(@NotNull Long menuItemId, @NotNull @Min(1) Integer quantity) {
        }
    }

