package com.foodplatform.ai_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MenuSearchResult(Long menuItemId, Long restaurantId, String restaurantName,
                               String cuisine, String city, String name, String description,
                               BigDecimal price, Boolean veg, String spiceLevel) {
}