package com.toursphere.event;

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

@Tag(name = "Events", description = "Tourism events, festivals and schedules")
@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @Operation(summary = "Search events")
    @GetMapping
    public List<EventDtos.EventDto> search(
            @RequestParam(required = false) EventStatus status,
            @RequestParam(required = false) Long destinationId,
            @RequestParam(defaultValue = "") String q) {
        return eventService.search(status, destinationId, q);
    }

    @Operation(summary = "Upcoming published events")
    @GetMapping("/upcoming")
    public List<EventDtos.EventDto> upcoming() {
        return eventService.upcoming();
    }

    @Operation(summary = "Get event detail")
    @GetMapping("/{id}")
    public EventDtos.EventDto get(@PathVariable Long id) {
        return eventService.get(id);
    }

    @Operation(summary = "Create an event")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER','DESTINATION_MANAGER','TOURISM_AUTHORITY','ADMIN')")
    @PostMapping
    public ResponseEntity<EventDtos.EventDto> create(@Valid @RequestBody EventDtos.CreateEventRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.create(request));
    }

    @Operation(summary = "Update event status")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER','DESTINATION_MANAGER','TOURISM_AUTHORITY','ADMIN')")
    @PutMapping("/{id}/status")
    public EventDtos.EventDto updateStatus(@PathVariable Long id, @RequestParam EventStatus status) {
        return eventService.updateStatus(id, status);
    }
}
