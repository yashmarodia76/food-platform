package com.foodplatform.restaurant_service.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxEventRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelay = 2000)
    public void publishPending() {
        List<OutboxEvent> pending = repository.findTop50ByStatusOrderByIdAsc("PENDING");
        for (OutboxEvent event : pending) {
            try {
                kafkaTemplate.send(event.getTopic(), event.getAggregateId(), event.getPayload())
                        .get(5, TimeUnit.SECONDS);
                event.setStatus("PUBLISHED");
                event.setPublishedAt(LocalDateTime.now());
                repository.save(event);
            } catch (Exception e) {
                log.warn("Could not publish outbox event {} - will retry: {}", event.getEventId(), e.getMessage());
                return; // stop here so events stay in order
            }
        }
    }
}