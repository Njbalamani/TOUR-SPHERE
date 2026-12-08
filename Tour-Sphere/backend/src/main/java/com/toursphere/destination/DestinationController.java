package com.toursphere.destination;

import com.toursphere.common.dto.PageResponse;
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

@Tag(name = "Destinations", description = "Destination discovery, details and management")
@RestController
@RequestMapping("/api/destinations")
public class DestinationController {

    private final DestinationService destinationService;

    public DestinationController(DestinationService destinationService) {
        this.destinationService = destinationService;
    }

    @Operation(summary = "Search destinations")
    @GetMapping
    public PageResponse<DestinationDtos.DestinationSummary> search(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return destinationService.search(q, categoryId, page, size);
    }

    @Operation(summary = "Featured destinations")
    @GetMapping("/featured")
    public List<DestinationDtos.DestinationSummary> featured() {
        return destinationService.featured();
    }

    @Operation(summary = "Destinations within a radius of a point (PostGIS-backed in production)")
    @GetMapping("/nearby")
    public List<DestinationDtos.NearbyResult> nearby(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(required = false) Double radiusKm) {
        return destinationService.nearby(lat, lng, radiusKm);
    }

    @Operation(summary = "Get destination by slug")
    @GetMapping("/{slug}")
    public DestinationDtos.DestinationDetail getBySlug(@PathVariable String slug) {
        return destinationService.getBySlug(slug);
    }

    @Operation(summary = "Register a destination")
    @PreAuthorize("hasAnyRole('TOURISM_AUTHORITY','DESTINATION_MANAGER','ADMIN')")
    @PostMapping
    public ResponseEntity<DestinationDtos.DestinationDetail> create(
            @Valid @RequestBody DestinationDtos.CreateDestinationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(destinationService.create(request));
    }

    @Operation(summary = "Update a destination")
    @PreAuthorize("hasAnyRole('TOURISM_AUTHORITY','DESTINATION_MANAGER','ADMIN')")
    @PutMapping("/{id}")
    public DestinationDtos.DestinationDetail update(@PathVariable Long id,
                                                    @Valid @RequestBody DestinationDtos.CreateDestinationRequest request) {
        return destinationService.update(id, request);
    }

    @Operation(summary = "Deactivate a destination")
    @PreAuthorize("hasAnyRole('TOURISM_AUTHORITY','ADMIN')")
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        destinationService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Add an attraction to a destination")
    @PreAuthorize("hasAnyRole('TOURISM_AUTHORITY','DESTINATION_MANAGER','ADMIN')")
    @PostMapping("/{id}/attractions")
    public ResponseEntity<DestinationDtos.AttractionDto> addAttraction(
            @PathVariable Long id, @RequestBody DestinationDtos.AttractionDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(destinationService.addAttraction(id, request));
    }

    @Operation(summary = "Add a gallery image to a destination")
    @PreAuthorize("hasAnyRole('TOURISM_AUTHORITY','DESTINATION_MANAGER','ADMIN')")
    @PostMapping("/{id}/images")
    public ResponseEntity<DestinationDtos.ImageDto> addImage(
            @PathVariable Long id, @RequestBody DestinationDtos.ImageDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(destinationService.addImage(id, request));
    }
}
