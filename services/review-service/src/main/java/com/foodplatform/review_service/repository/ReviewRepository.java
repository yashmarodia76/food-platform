package com.foodplatform.review_service.repository;

import com.foodplatform.review_service.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByRestaurantIdOrderByIdDesc(Long restaurantId);

    long countByRestaurantId(Long restaurantId);

    @Query("select avg(r.rating) from Review r where r.restaurantId = :restaurantId")
    Double averageRating(@Param("restaurantId") Long restaurantId);
}