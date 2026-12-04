package com.foodplatform.notification_service.service;

import com.foodplatform.notification_service.entity.Notification;
import com.foodplatform.notification_service.entity.ProcessedEvent;
import com.foodplatform.notification_service.event.OrderCreatedEvent;
import com.foodplatform.notification_service.repository.NotificationRepository;
import com.foodplatform.notification_service.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final ProcessedEventRepository processedEvents;
    private final NotificationRepository notifications;

    @Transactional
    public void handle(OrderCreatedEvent event) {
        if (processedEvents.existsById(event.eventId())) {
            log.info("Duplicate event {} ignored", event.eventId());
            return;
        }

        Notification notification = new Notification();
        notification.setOrderId(event.orderId());
        notification.setCustomerId(event.customerId());
        notification.setMessage("Your order #" + event.orderId()
                + " is confirmed. Total: " + event.total());
        notifications.save(notification);

        ProcessedEvent processed = new ProcessedEvent();
        processed.setEventId(event.eventId());
        processedEvents.save(processed);

        log.info("NOTIFICATION -> customer {}: {}", event.customerId(), notification.getMessage());
    }
}