package com.foodplatform.notification_service.consumer;

import com.foodplatform.notification_service.event.OrderCreatedEvent;
import com.foodplatform.notification_service.event.OrderStatusChangedEvent;
import com.foodplatform.notification_service.service.NotificationService;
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
    private final NotificationService notificationService;

    @KafkaListener(topics = "order.created", groupId = "notification-service")
    public void onOrderCreated(String payload) {
        log.info("Received order.created: {}", payload);
        OrderCreatedEvent event = objectMapper.readValue(payload, OrderCreatedEvent.class);
        notificationService.handleCreated(event);
    }

    @KafkaListener(topics = "order.status-changed", groupId = "notification-service")
    public void onOrderStatusChanged(String payload) {
        log.info("Received order.status-changed: {}", payload);
        OrderStatusChangedEvent event = objectMapper.readValue(payload, OrderStatusChangedEvent.class);
        notificationService.handleStatusChanged(event);
    }
}