package com.toursphere.recommendation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Recommendations", description = "AI-powered personalised destination recommendations")
@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @Operation(summary = "Get personalised destination recommendations with explanations")
    @PostMapping
    public RecommendationDtos.RecommendationResponse recommend(
            @Valid @RequestBody RecommendationDtos.RecommendationRequest request) {
        return recommendationService.recommend(request);
    }

    @Operation(summary = "Find destinations similar to a given destination")
    @GetMapping("/similar/{destinationId}")
    public List<RecommendationDtos.RecommendationItem> similar(
            @PathVariable Long destinationId,
            @RequestParam(defaultValue = "4") int limit) {
        return recommendationService.similar(destinationId, limit);
    }
}
