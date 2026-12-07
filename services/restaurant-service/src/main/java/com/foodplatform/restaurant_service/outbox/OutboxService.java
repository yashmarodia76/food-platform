package com.foodplatform.restaurant_service.outbox;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
public class OutboxService {

    private final OutboxEventRepository repository;
    private final ObjectMapper objectMapper;

    public OutboxService(OutboxEventRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    /** MANDATORY: must be called inside the caller's transaction, so the outbox row commits with the order. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(String topic, String aggregateId, String eventType,
                       String eventId, Object payload) {
        OutboxEvent event = new OutboxEvent();
        event.setEventId(eventId);
        event.setAggregateId(aggregateId);
        event.setEventType(eventType);
        event.setTopic(topic);
        event.setPayload(objectMapper.writeValueAsString(payload));
        repository.save(event);
    }
}