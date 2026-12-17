package com.ebookstore.controller;

import com.ebookstore.dto.BookDTOs.BookDTO;
import com.ebookstore.service.RecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
@Tag(name = "Recommendations", description = "AI-augmented book recommendation engine based on user order history")
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get personalized book recommendations based on user order history (Slide 3 & Slide 7)")
    public ResponseEntity<List<BookDTO>> getUserRecommendations(@PathVariable Long userId) {
        return ResponseEntity.ok(recommendationService.getRecommendationsForUser(userId));
    }

    @GetMapping("/trending")
    @Operation(summary = "Get trending and top-rated books across the platform")
    public ResponseEntity<List<BookDTO>> getTrendingRecommendations() {
        return ResponseEntity.ok(recommendationService.getTrendingRecommendations());
    }
}
