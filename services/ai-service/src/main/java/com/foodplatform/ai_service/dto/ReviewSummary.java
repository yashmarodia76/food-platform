package com.foodplatform.ai_service.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ReviewSummary(Long restaurantId, int reviewCount, double averageRating,
                            String summary, List<String> topKeywords, boolean usedLlm,
                            LocalDateTime generatedAt) {
}