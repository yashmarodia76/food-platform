package com.foodplatform.restaurant_service.service;

import com.foodplatform.restaurant_service.entity.MenuItem;
import com.foodplatform.restaurant_service.entity.Restaurant;
import com.foodplatform.restaurant_service.event.OrderCreatedEvent;
import com.foodplatform.restaurant_service.event.OrderDecisionEvent;
import com.foodplatform.restaurant_service.outbox.OutboxService;
import com.foodplatform.restaurant_service.repository.MenuItemRepository;
import com.foodplatform.restaurant_service.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderValidationService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final OutboxService outboxService;

    @Transactional
    public void decide(OrderCreatedEvent event) {
        String problem = findProblem(event);
        boolean accepted = problem == null;

        OrderDecisionEvent decision = new OrderDecisionEvent(UUID.randomUUID().toString(),
                event.orderId(), accepted ? "ACCEPTED" : "REJECTED", problem);
        outboxService.record(accepted ? "order.accepted" : "order.rejected",
                String.valueOf(event.orderId()),
                accepted ? "ORDER_ACCEPTED" : "ORDER_REJECTED",
                decision.eventId(), decision);

        log.info("Order {} {}{}", event.orderId(), decision.decision(),
                accepted ? "" : " (" + problem + ")");
    }

    private String findProblem(OrderCreatedEvent event) {
        Restaurant restaurant = restaurantRepository.findById(event.restaurantId()).orElse(null);
        if (restaurant == null) {
            return "Restaurant not found";
        }
        if (!"ACTIVE".equals(restaurant.getStatus())) {
            return "Restaurant is not accepting orders";
        }
        List<OrderCreatedEvent.Line> items = event.items() == null ? List.of() : event.items();
        for (OrderCreatedEvent.Line line : items) {
            MenuItem item = menuItemRepository.findById(line.menuItemId()).orElse(null);
            if (item == null || Boolean.FALSE.equals(item.getAvailable())) {
                return "Item " + line.menuItemId() + " is no longer available";
            }
        }
        return null;
    }
}