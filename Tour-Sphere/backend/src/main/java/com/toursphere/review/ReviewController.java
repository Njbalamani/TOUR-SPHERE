package com.toursphere.review;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Reviews", description = "Ratings and feedback for destinations, businesses, guides and events")
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @Operation(summary = "List reviews for a target")
    @GetMapping
    public List<ReviewDtos.ReviewDto> byTarget(@RequestParam ReviewTargetType targetType,
                                               @RequestParam Long targetId) {
        return reviewService.byTarget(targetType, targetId);
    }

    @Operation(summary = "Rating summary for a target")
    @GetMapping("/summary")
    public ReviewDtos.RatingSummary summary(@RequestParam ReviewTargetType targetType,
                                            @RequestParam Long targetId) {
        return reviewService.summary(targetType, targetId);
    }

    @Operation(summary = "Current user's reviews")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/mine")
    public List<ReviewDtos.ReviewDto> mine() {
        return reviewService.mine();
    }

    @Operation(summary = "Create a review")
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ReviewDtos.ReviewDto> create(@Valid @RequestBody ReviewDtos.CreateReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.create(request));
    }

    @Operation(summary = "Update a review")
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public ReviewDtos.ReviewDto update(@PathVariable Long id,
                                       @Valid @RequestBody ReviewDtos.CreateReviewRequest request) {
        return reviewService.update(id, request);
    }

    @Operation(summary = "Delete a review")
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reviewService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
