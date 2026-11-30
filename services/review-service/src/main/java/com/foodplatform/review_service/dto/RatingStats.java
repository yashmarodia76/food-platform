package com.foodplatform.review_service.dto;

public record RatingStats(Long restaurantId, long reviewCount, double averageRating) {
}