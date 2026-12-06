package com.foodplatform.restaurant_service.dto;

import java.math.BigDecimal;

public record MenuSearchResult(Long menuItemId, Long restaurantId, String restaurantName,
                               String cuisine, String city, String name, String description,
                               BigDecimal price, Boolean veg, String spiceLevel) {
}