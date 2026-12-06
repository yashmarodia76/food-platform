package com.foodplatform.ai_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SearchFilters(String cuisine, String city, Boolean veg,
                            BigDecimal maxPrice, String spiceLevel, String keyword) {
}