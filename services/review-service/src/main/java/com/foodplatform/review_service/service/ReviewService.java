package com.foodplatform.review_service.service;

import com.foodplatform.review_service.dto.CreateReviewRequest;
import com.foodplatform.review_service.dto.ReviewResponse;
import com.foodplatform.review_service.entity.Review;
import com.foodplatform.review_service.event.ReviewSubmittedEvent;
import com.foodplatform.review_service.outbox.OutboxService;
import com.foodplatform.review_service.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final OutboxService outboxService;

    @Transactional
    public ReviewResponse create(Long restaurantId, CreateReviewRequest request) {
        Review review = new Review();
        review.setRestaurantId(restaurantId);
        review.setCustomerId(request.customerId());
        review.setRating(request.rating());
        review.setComment(request.comment());
        Review saved = reviewRepository.save(review);

        ReviewSubmittedEvent event = new ReviewSubmittedEvent(UUID.randomUUID().toString(),
                saved.getId(), restaurantId, saved.getCustomerId(), saved.getRating(),
                LocalDateTime.now());
        outboxService.record("review.submitted", String.valueOf(restaurantId),
                "REVIEW_SUBMITTED", event.eventId(), event);

        return ReviewResponse.from(saved);
    }
}