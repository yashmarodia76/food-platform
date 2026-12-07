package com.foodplatform.review_service.controller;

import com.foodplatform.review_service.dto.CreateReviewRequest;
import com.foodplatform.review_service.dto.RatingStats;
import com.foodplatform.review_service.dto.ReviewResponse;
import com.foodplatform.review_service.repository.ReviewRepository;
import com.foodplatform.review_service.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final ReviewService reviewService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@PathVariable Long restaurantId,
                                 @Valid @RequestBody CreateReviewRequest request) {
        return reviewService.create(restaurantId, request);
    }

    @GetMapping
    public List<ReviewResponse> list(@PathVariable Long restaurantId) {
        return reviewRepository.findByRestaurantIdOrderByIdDesc(restaurantId)
                .stream().map(ReviewResponse::from).toList();
    }

    @GetMapping("/stats")
    public RatingStats stats(@PathVariable Long restaurantId) {
        Double avg = reviewRepository.averageRating(restaurantId);
        return new RatingStats(restaurantId,
                reviewRepository.countByRestaurantId(restaurantId),
                avg == null ? 0.0 : Math.round(avg * 10) / 10.0);
    }
}