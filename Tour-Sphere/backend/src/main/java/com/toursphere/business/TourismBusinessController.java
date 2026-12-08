package com.toursphere.business;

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

@Tag(name = "Tourism Businesses", description = "Business directory, verification and service listings")
@RestController
@RequestMapping("/api/businesses")
public class TourismBusinessController {

    private final TourismBusinessService businessService;

    public TourismBusinessController(TourismBusinessService businessService) {
        this.businessService = businessService;
    }

    @Operation(summary = "Search tourism businesses")
    @GetMapping
    public PageResponse<BusinessDtos.BusinessSummary> search(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) BusinessType type,
            @RequestParam(required = false) Long destinationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return businessService.search(q, type, destinationId, page, size);
    }

    @Operation(summary = "Top verified businesses")
    @GetMapping("/top")
    public List<BusinessDtos.BusinessSummary> top() {
        return businessService.topVerified();
    }

    @Operation(summary = "Businesses owned by the current user")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/mine")
    public List<BusinessDtos.BusinessSummary> mine() {
        return businessService.mine();
    }

    @Operation(summary = "Get business detail")
    @GetMapping("/{id}")
    public BusinessDtos.BusinessDetail get(@PathVariable Long id) {
        return businessService.get(id);
    }

    @Operation(summary = "Get available services for a business")
    @GetMapping("/{id}/services")
    public List<BusinessDtos.ServiceDto> services(@PathVariable Long id) {
        return businessService.services(id);
    }

    @Operation(summary = "Register a tourism business")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER','ADMIN')")
    @PostMapping
    public ResponseEntity<BusinessDtos.BusinessDetail> create(
            @Valid @RequestBody BusinessDtos.CreateBusinessRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(businessService.create(request));
    }

    @Operation(summary = "Update a tourism business")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER','TOURISM_AUTHORITY','ADMIN')")
    @PutMapping("/{id}")
    public BusinessDtos.BusinessDetail update(@PathVariable Long id,
                                              @Valid @RequestBody BusinessDtos.CreateBusinessRequest request) {
        return businessService.update(id, request);
    }

    @Operation(summary = "Add a service listing")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER','TOURISM_AUTHORITY','ADMIN')")
    @PostMapping("/{id}/services")
    public ResponseEntity<BusinessDtos.ServiceDto> addService(
            @PathVariable Long id, @Valid @RequestBody BusinessDtos.CreateServiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(businessService.addService(id, request));
    }

    @Operation(summary = "Add an accommodation listing")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER','TOURISM_AUTHORITY','ADMIN')")
    @PostMapping("/{id}/accommodations")
    public ResponseEntity<BusinessDtos.AccommodationDto> addAccommodation(
            @PathVariable Long id, @Valid @RequestBody BusinessDtos.CreateAccommodationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(businessService.addAccommodation(id, request));
    }

    @Operation(summary = "Verify or reject a business")
    @PreAuthorize("hasAnyRole('TOURISM_AUTHORITY','ADMIN')")
    @PutMapping("/{id}/verification")
    public BusinessDtos.BusinessDetail verify(@PathVariable Long id,
                                              @Valid @RequestBody BusinessDtos.VerificationRequest request) {
        return businessService.verify(id, request.status());
    }
}
