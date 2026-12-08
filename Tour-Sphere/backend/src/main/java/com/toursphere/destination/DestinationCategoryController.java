package com.toursphere.destination;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Destination Categories")
@RestController
@RequestMapping("/api/destination-categories")
public class DestinationCategoryController {

    private final DestinationService destinationService;

    public DestinationCategoryController(DestinationService destinationService) {
        this.destinationService = destinationService;
    }

    @Operation(summary = "List destination categories")
    @GetMapping
    public List<DestinationDtos.CategoryDto> list() {
        return destinationService.categories();
    }

    @Operation(summary = "Create a destination category")
    @PreAuthorize("hasAnyRole('TOURISM_AUTHORITY','DESTINATION_MANAGER','ADMIN')")
    @PostMapping
    public ResponseEntity<DestinationDtos.CategoryDto> create(@RequestBody DestinationDtos.CategoryDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(destinationService.createCategory(request));
    }
}
