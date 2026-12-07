package com.foodplatform.order_service.service;

import com.foodplatform.order_service.client.MenuItemDto;
import com.foodplatform.order_service.client.RestaurantClient;
import com.foodplatform.order_service.dto.CreateOrderRequest;
import com.foodplatform.order_service.dto.OrderResponse;
import com.foodplatform.order_service.entity.Order;
import com.foodplatform.order_service.entity.OrderItem;
import com.foodplatform.order_service.entity.OrderStatus;
import com.foodplatform.order_service.event.OrderCreatedEvent;
import com.foodplatform.order_service.event.OrderStatusChangedEvent;
import com.foodplatform.order_service.outbox.OutboxService;
import com.foodplatform.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestaurantClient restaurantClient;
    private final OutboxService outboxService;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Order order = new Order();
        order.setCustomerId(request.customerId());
        order.setRestaurantId(request.restaurantId());

        BigDecimal total = BigDecimal.ZERO;

        for (CreateOrderRequest.Item line : request.items()) {
            MenuItemDto menuItem = fetchMenuItem(line.menuItemId());

            if (!menuItem.restaurantId().equals(request.restaurantId())) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "Item " + menuItem.id() + " does not belong to restaurant " + request.restaurantId());
            }
            if (Boolean.FALSE.equals(menuItem.available())) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "Item " + menuItem.name() + " is not available");
            }

            OrderItem item = new OrderItem();
            item.setMenuItemId(menuItem.id());
            item.setName(menuItem.name());
            item.setPrice(menuItem.price());
            item.setQuantity(line.quantity());
            order.addItem(item);

            total = total.add(menuItem.price().multiply(BigDecimal.valueOf(line.quantity())));
        }

        order.setTotal(total);
        Order saved = orderRepository.save(order);

        List<OrderCreatedEvent.Line> lines = saved.getItems().stream()
                .map(i -> new OrderCreatedEvent.Line(i.getMenuItemId(), i.getQuantity()))
                .toList();
        OrderCreatedEvent event = new OrderCreatedEvent(UUID.randomUUID().toString(),
                saved.getId(), saved.getCustomerId(), saved.getRestaurantId(),
                saved.getTotal(), LocalDateTime.now(), lines);
        outboxService.record("order.created", String.valueOf(saved.getId()),
                "ORDER_CREATED", event.eventId(), event);

        return OrderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatus newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        OrderStatus oldStatus = order.getStatus();
        if (!oldStatus.canTransitionTo(newStatus)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot change order from " + oldStatus + " to " + newStatus);
        }

        order.setStatus(newStatus);
        Order saved = orderRepository.save(order);

        OrderStatusChangedEvent event = new OrderStatusChangedEvent(UUID.randomUUID().toString(),
                saved.getId(), saved.getCustomerId(), saved.getRestaurantId(),
                oldStatus.name(), newStatus.name(), LocalDateTime.now());
        outboxService.record("order.status-changed", String.valueOf(saved.getId()),
                "ORDER_STATUS_CHANGED", event.eventId(), event);

        return OrderResponse.from(saved);
    }

    @Transactional
    public OrderResponse cancel(Long id) {
        return updateStatus(id, OrderStatus.CANCELLED);
    }

    /**
     * Saga step: the restaurant accepted or rejected the order.
     * Idempotent: only an order still in CREATED is touched, so duplicates and late
     * decisions (for example after the customer already cancelled) are ignored.
     */
    @Transactional
    public void applyDecision(Long orderId, boolean accepted, String reason) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            log.warn("Decision for unknown order {} ignored", orderId);
            return;
        }
        if (order.getStatus() != OrderStatus.CREATED) {
            log.info("Decision for order {} ignored, it is already {}", orderId, order.getStatus());
            return;
        }
        if (accepted) {
            updateStatus(orderId, OrderStatus.CONFIRMED);
            log.info("Order {} confirmed by restaurant", orderId);
        } else {
            updateStatus(orderId, OrderStatus.CANCELLED);
            log.info("Order {} cancelled, restaurant rejected it: {}", orderId, reason);
        }
    }

    private MenuItemDto fetchMenuItem(Long menuItemId) {
        try {
            MenuItemDto dto = restaurantClient.getMenuItem(menuItemId);
            if (dto == null) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "Menu item " + menuItemId + " not found");
            }
            return dto;
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Restaurant service is unavailable, please try again later");
        }
    }
}