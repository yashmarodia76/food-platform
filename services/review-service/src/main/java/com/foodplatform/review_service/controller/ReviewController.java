package com.foodplatform.review_service.controller;

import com.foodplatform.review_service.dto.CreateReviewRequest;
import com.foodplatform.review_service.dto.RatingStats;
import com.foodplatform.review_service.dto.ReviewResponse;
import com.foodplatform.review_service.entity.Review;
import com.foodplatform.review_service.repository.ReviewRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/reviews")
public class ReviewController {

    private final ReviewRepository reviewRepository;

    public ReviewController(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@PathVariable Long restaurantId,
                                 @Valid @RequestBody CreateReviewRequest request) {
        Review review = new Review();
        review.setRestaurantId(restaurantId);
        review.setCustomerId(request.customerId());
        review.setRating(request.rating());
        review.setComment(request.comment());
        return ReviewResponse.from(reviewRepository.save(review));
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