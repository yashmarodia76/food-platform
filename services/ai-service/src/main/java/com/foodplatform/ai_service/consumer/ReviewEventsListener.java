package com.foodplatform.ai_service.consumer;

import com.foodplatform.ai_service.event.ReviewSubmittedEvent;
import com.foodplatform.ai_service.service.SummaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReviewEventsListener {

    private final ObjectMapper objectMapper;
    private final SummaryService summaryService;

    @KafkaListener(topics = "review.submitted", groupId = "ai-service")
    public void onReviewSubmitted(String payload) {
        log.info("Received review.submitted: {}", payload);
        ReviewSubmittedEvent event = objectMapper.readValue(payload, ReviewSubmittedEvent.class);
        summaryService.refresh(event.restaurantId());
        log.info("Summary refreshed for restaurant {}", event.restaurantId());
    }
}