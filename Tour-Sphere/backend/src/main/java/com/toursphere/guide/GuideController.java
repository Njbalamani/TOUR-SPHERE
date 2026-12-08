package com.toursphere.guide;

import com.toursphere.business.VerificationStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Guides", description = "Local guide management, availability and verification")
@RestController
@RequestMapping("/api/guides")
public class GuideController {

    private final GuideService guideService;

    public GuideController(GuideService guideService) {
        this.guideService = guideService;
    }

    @Operation(summary = "Search guides")
    @GetMapping
    public List<GuideDtos.GuideSummary> search(
            @RequestParam(required = false) Long destinationId,
            @RequestParam(defaultValue = "") String q) {
        return guideService.search(destinationId, q);
    }

    @Operation(summary = "Get guide detail with availability")
    @GetMapping("/{id}")
    public GuideDtos.GuideDetail get(@PathVariable Long id) {
        return guideService.get(id);
    }

    @Operation(summary = "Get guide availability")
    @GetMapping("/{id}/availability")
    public List<GuideDtos.AvailabilityDto> availability(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return guideService.availability(id, from, to);
    }

    @Operation(summary = "Current user's guide profile")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/mine")
    public List<GuideDtos.GuideSummary> mine() {
        return guideService.mine();
    }

    @Operation(summary = "Register as a local guide")
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<GuideDtos.GuideSummary> register(
            @Valid @RequestBody GuideDtos.RegisterGuideRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(guideService.register(request));
    }

    @Operation(summary = "Update a guide profile")
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public GuideDtos.GuideSummary update(@PathVariable Long id,
                                         @Valid @RequestBody GuideDtos.RegisterGuideRequest request) {
        return guideService.update(id, request);
    }

    @Operation(summary = "Add guide availability")
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/availability")
    public ResponseEntity<GuideDtos.AvailabilityDto> addAvailability(
            @PathVariable Long id, @Valid @RequestBody GuideDtos.AvailabilityRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(guideService.addAvailability(id, request));
    }

    @Operation(summary = "Verify or reject a guide")
    @PreAuthorize("hasAnyRole('TOURISM_AUTHORITY','ADMIN')")
    @PutMapping("/{id}/verification")
    public GuideDtos.GuideSummary verify(@PathVariable Long id,
                                         @RequestParam VerificationStatus status) {
        return guideService.verify(id, status);
    }
}
