package com.foodplatform.ai_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ReviewDto(Long id, Long customerId, Integer rating, String comment) {
}