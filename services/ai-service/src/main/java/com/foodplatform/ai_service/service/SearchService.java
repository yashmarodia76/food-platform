package com.foodplatform.ai_service.service;

import com.foodplatform.ai_service.client.AnthropicClient;
import com.foodplatform.ai_service.client.RestaurantSearchClient;
import com.foodplatform.ai_service.dto.MenuSearchResult;
import com.foodplatform.ai_service.dto.SearchFilters;
import com.foodplatform.ai_service.dto.SearchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService {

    private final AnthropicClient anthropic;
    private final QueryInterpreter interpreter;
    private final RestaurantSearchClient restaurantClient;

    public SearchResponse search(String query) {
        SearchFilters filters;
        boolean usedLlm = false;

        if (anthropic.isConfigured()) {
            try {
                filters = interpreter.parseWithLlm(query);
                usedLlm = true;
            } catch (Exception e) {
                log.warn("LLM parsing failed, using rule-based fallback: {}", e.getMessage());
                filters = interpreter.parseWithRules(query);
            }
        } else {
            filters = interpreter.parseWithRules(query);
        }

        try {
            List<MenuSearchResult> results = restaurantClient.search(filters);
            return new SearchResponse(query, filters, usedLlm, results);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Restaurant service is unavailable, please try again later");
        }
    }
}