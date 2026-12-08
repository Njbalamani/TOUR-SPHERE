package com.toursphere.activity;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

import java.util.List;

@Tag(name = "Activities", description = "Bookable and itinerary activities")
@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @Operation(summary = "Search activities")
    @GetMapping
    public List<ActivityDtos.ActivityDto> search(
            @RequestParam(required = false) Long destinationId,
            @RequestParam(defaultValue = "") String q) {
        return activityService.search(destinationId, q);
    }

    @Operation(summary = "Get activity detail")
    @GetMapping("/{id}")
    public ActivityDtos.ActivityDto get(@PathVariable Long id) {
        return activityService.get(id);
    }

    @Operation(summary = "Create an activity")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER','DESTINATION_MANAGER','TOURISM_AUTHORITY','ADMIN')")
    @PostMapping
    public ResponseEntity<ActivityDtos.ActivityDto> create(
            @Valid @RequestBody ActivityDtos.CreateActivityRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(activityService.create(request));
    }

    @Operation(summary = "Deactivate an activity")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER','DESTINATION_MANAGER','TOURISM_AUTHORITY','ADMIN')")
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        activityService.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
