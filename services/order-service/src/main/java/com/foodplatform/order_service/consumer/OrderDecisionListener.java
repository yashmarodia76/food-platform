package com.foodplatform.order_service.consumer;

import com.foodplatform.order_service.event.OrderDecisionEvent;
import com.foodplatform.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderDecisionListener {

    private final ObjectMapper objectMapper;
    private final OrderService orderService;

    @KafkaListener(topics = "order.accepted", groupId = "order-service")
    public void onAccepted(String payload) {
        log.info("Received order.accepted: {}", payload);
        OrderDecisionEvent event = objectMapper.readValue(payload, OrderDecisionEvent.class);
        orderService.applyDecision(event.orderId(), true, null);
    }

    @KafkaListener(topics = "order.rejected", groupId = "order-service")
    public void onRejected(String payload) {
        log.info("Received order.rejected: {}", payload);
        OrderDecisionEvent event = objectMapper.readValue(payload, OrderDecisionEvent.class);
        orderService.applyDecision(event.orderId(), false, event.reason());
    }
}