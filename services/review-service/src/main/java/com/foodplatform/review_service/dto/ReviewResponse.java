package com.foodplatform.review_service.dto;

import com.foodplatform.review_service.entity.Review;

import java.time.LocalDateTime;

public record ReviewResponse(Long id, Long restaurantId, Long customerId,
                             Integer rating, String comment, LocalDateTime createdAt) {

    public static ReviewResponse from(Review r) {
        return new ReviewResponse(r.getId(), r.getRestaurantId(), r.getCustomerId(),
                r.getRating(), r.getComment(), r.getCreatedAt());
    }
}