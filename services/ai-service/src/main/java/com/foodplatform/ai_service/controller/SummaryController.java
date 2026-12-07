package com.foodplatform.ai_service.controller;

import com.foodplatform.ai_service.dto.ReviewSummary;
import com.foodplatform.ai_service.service.SummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class SummaryController {

    private final SummaryService summaryService;

    @GetMapping("/restaurants/{restaurantId}/summary")
    public ReviewSummary summary(@PathVariable Long restaurantId) {
        return summaryService.get(restaurantId);
    }
}