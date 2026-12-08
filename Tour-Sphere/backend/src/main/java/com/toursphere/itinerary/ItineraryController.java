package com.toursphere.itinerary;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Itineraries", description = "Multi-day itinerary planning, sharing and export")
@RestController
@RequestMapping("/api/itineraries")
public class ItineraryController {

    private final ItineraryService itineraryService;
    private final ItineraryGeneratorService generatorService;

    public ItineraryController(ItineraryService itineraryService,
                               ItineraryGeneratorService generatorService) {
        this.itineraryService = itineraryService;
        this.generatorService = generatorService;
    }

    @Operation(summary = "List the current user's itineraries")
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public List<ItineraryDtos.ItinerarySummary> mine() {
        return itineraryService.listMine();
    }

    @Operation(summary = "Create an itinerary")
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ItineraryDtos.ItineraryDetail> create(
            @Valid @RequestBody ItineraryDtos.CreateItineraryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(itineraryService.create(request));
    }

    @Operation(summary = "Get an itinerary")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ItineraryDtos.ItineraryDetail get(@PathVariable Long id) {
        return itineraryService.get(id);
    }

    @Operation(summary = "Add an item to an itinerary")
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/items")
    public ItineraryDtos.ItineraryDetail addItem(@PathVariable Long id,
                                                 @Valid @RequestBody ItineraryDtos.AddItemRequest request) {
        return itineraryService.addItem(id, request);
    }

    @Operation(summary = "Remove an item from an itinerary")
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}/items/{itemId}")
    public ItineraryDtos.ItineraryDetail removeItem(@PathVariable Long id, @PathVariable Long itemId) {
        return itineraryService.removeItem(id, itemId);
    }

    @Operation(summary = "Enable public sharing for an itinerary")
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/share")
    public ItineraryDtos.ShareResponse share(@PathVariable Long id) {
        return itineraryService.share(id);
    }

    @Operation(summary = "Disable public sharing for an itinerary")
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}/share")
    public ItineraryDtos.ShareResponse unshare(@PathVariable Long id) {
        return itineraryService.unshare(id);
    }

    @Operation(summary = "View a shared itinerary")
    @GetMapping("/shared/{token}")
    public ItineraryDtos.ItineraryDetail shared(@PathVariable String token) {
        return itineraryService.getByShareToken(token);
    }

    @Operation(summary = "Export an itinerary as Markdown text")
    @PreAuthorize("isAuthenticated()")
    @GetMapping(value = "/{id}/export", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> export(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=itinerary-" + id + ".md")
                .body(itineraryService.exportText(id));
    }

    @Operation(summary = "Generate a baseline day-wise itinerary from real destination/activity data")
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/generate")
    public ResponseEntity<ItineraryDtos.GeneratedItineraryResponse> generate(
            @Valid @RequestBody ItineraryDtos.GenerateItineraryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(generatorService.generate(request));
    }
}
