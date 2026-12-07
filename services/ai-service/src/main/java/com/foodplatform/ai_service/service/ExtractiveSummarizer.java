package com.foodplatform.ai_service.service;

import com.foodplatform.ai_service.dto.ReviewDto;
import com.foodplatform.ai_service.dto.ReviewSummary;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
public class ExtractiveSummarizer {

    private static final Set<String> STOP_WORDS = Set.of(
            "the", "and", "but", "was", "were", "are", "this", "that", "with", "very", "have",
            "had", "has", "for", "our", "you", "they", "too", "really", "just", "not", "did",
            "would", "will", "from", "its", "also", "been", "than", "then", "there", "their");

    public ReviewSummary summarize(Long restaurantId, List<ReviewDto> reviews) {
        int count = reviews.size();
        double average = reviews.stream().mapToInt(ReviewDto::rating).average().orElse(0);
        average = Math.round(average * 10) / 10.0;
        long positive = reviews.stream().filter(r -> r.rating() >= 4).count();
        List<String> keywords = topKeywords(reviews, 5);

        StringBuilder text = new StringBuilder();
        text.append("Rated ").append(average).append("/5 from ").append(count)
                .append(count == 1 ? " review. " : " reviews. ");
        text.append(positive).append(" of ").append(count).append(" rated 4 or above. ");
        if (!keywords.isEmpty()) {
            text.append("Often mentioned: ").append(String.join(", ", keywords)).append(". ");
        }

        Optional<ReviewDto> best = reviews.stream()
                .filter(r -> hasText(r.comment()))
                .max(Comparator.comparingInt(ReviewDto::rating));
        best.ifPresent(r -> text.append("Top review (").append(r.rating()).append("/5): \"")
                .append(clip(r.comment(), 120)).append("\". "));

        Optional<ReviewDto> worst = reviews.stream()
                .filter(r -> hasText(r.comment()) && r.rating() <= 2)
                .min(Comparator.comparingInt(ReviewDto::rating));
        worst.ifPresent(r -> text.append("Lowest review (").append(r.rating()).append("/5): \"")
                .append(clip(r.comment(), 120)).append("\"."));

        return new ReviewSummary(restaurantId, count, average, text.toString().trim(),
                keywords, false, LocalDateTime.now());
    }

    private List<String> topKeywords(List<ReviewDto> reviews, int limit) {
        Map<String, Integer> counts = new HashMap<>();
        for (ReviewDto r : reviews) {
            if (!hasText(r.comment())) continue;
            for (String word : r.comment().toLowerCase(Locale.ROOT).split("[^\\p{L}]+")) {
                if (word.length() >= 4 && !STOP_WORDS.contains(word)) {
                    counts.merge(word, 1, Integer::sum);
                }
            }
        }
        return counts.entrySet().stream()
                .filter(e -> e.getValue() >= 2)
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .toList();
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }

    private static String clip(String s, int max) {
        String c = s.replace("\"", "'").replaceAll("\\s+", " ").trim();
        return c.length() <= max ? c : c.substring(0, max) + "...";
    }
}