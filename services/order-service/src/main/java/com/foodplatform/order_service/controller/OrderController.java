package com.foodplatform.order_service.controller;

import com.foodplatform.order_service.dto.CreateOrderRequest;
import com.foodplatform.order_service.dto.OrderResponse;
import com.foodplatform.order_service.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.foodplatform.order_service.event.OrderCreatedEvent;
import com.foodplatform.order_service.outbox.OutboxService;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final OutboxService outboxService;

    public OrderController(OrderService orderService,OutboxService outboxService) {
        this.orderService = orderService;
        this.outboxService = outboxService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);

    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id) {
        return orderService.getOrder(id);
    }
}
