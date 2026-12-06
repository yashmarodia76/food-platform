package com.foodplatform.ai_service.controller;

import com.foodplatform.ai_service.dto.SearchRequest;
import com.foodplatform.ai_service.dto.SearchResponse;
import com.foodplatform.ai_service.service.SearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @PostMapping("/search")
    public SearchResponse search(@Valid @RequestBody SearchRequest request) {
        return searchService.search(request.query());
    }
}