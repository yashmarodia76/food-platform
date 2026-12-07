package com.foodplatform.notification_service.service;

import com.foodplatform.notification_service.entity.Notification;
import com.foodplatform.notification_service.entity.ProcessedEvent;
import com.foodplatform.notification_service.event.OrderCreatedEvent;
import com.foodplatform.notification_service.event.OrderStatusChangedEvent;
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
    public void handleCreated(OrderCreatedEvent event) {
        deliver(event.eventId(), event.orderId(), event.customerId(),
                "We received your order #" + event.orderId() + ". Total: " + event.total());
    }

    @Transactional
    public void handleStatusChanged(OrderStatusChangedEvent event) {
        deliver(event.eventId(), event.orderId(), event.customerId(), describe(event));
    }

    private void deliver(String eventId, Long orderId, Long customerId, String message) {
        if (processedEvents.existsById(eventId)) {
            log.info("Duplicate event {} ignored", eventId);
            return;
        }

        Notification notification = new Notification();
        notification.setOrderId(orderId);
        notification.setCustomerId(customerId);
        notification.setMessage(message);
        notifications.save(notification);

        ProcessedEvent processed = new ProcessedEvent();
        processed.setEventId(eventId);
        processedEvents.save(processed);

        log.info("NOTIFICATION -> customer {}: {}", customerId, message);
    }

    private String describe(OrderStatusChangedEvent e) {
        String prefix = "Update on your order #" + e.orderId() + ": ";
        return switch (e.newStatus()) {
            case "CONFIRMED" -> prefix + "the restaurant confirmed it.";
            case "PREPARING" -> prefix + "your food is being prepared.";
            case "OUT_FOR_DELIVERY" -> prefix + "it is out for delivery.";
            case "DELIVERED" -> prefix + "it was delivered. Enjoy!";
            case "CANCELLED" -> prefix + "it was cancelled.";
            default -> prefix + "status changed to " + e.newStatus() + ".";
        };
    }
}