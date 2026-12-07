package com.foodplatform.order_service.dto;

import com.foodplatform.order_service.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(@NotNull OrderStatus status) {
}