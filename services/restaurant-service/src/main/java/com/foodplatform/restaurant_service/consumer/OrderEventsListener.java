package com.foodplatform.restaurant_service.consumer;

import com.foodplatform.restaurant_service.event.OrderCreatedEvent;
import com.foodplatform.restaurant_service.service.OrderValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventsListener {

    private final ObjectMapper objectMapper;
    private final OrderValidationService validationService;

    @KafkaListener(topics = "order.created", groupId = "restaurant-service")
    public void onOrderCreated(String payload) {
        log.info("Received order.created: {}", payload);
        OrderCreatedEvent event = objectMapper.readValue(payload, OrderCreatedEvent.class);
        validationService.decide(event);
    }
}