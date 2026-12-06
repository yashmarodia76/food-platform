package com.foodplatform.ai_service.dto;

import java.util.List;

public record SearchResponse(String query, SearchFilters filters, boolean usedLlm,
                             List<MenuSearchResult> results) {
}