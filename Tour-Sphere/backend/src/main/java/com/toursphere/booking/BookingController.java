package com.toursphere.booking;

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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Bookings", description = "Reservations, cancellations and booking requests")
@RestController
@RequestMapping("/api/reservations")
@PreAuthorize("isAuthenticated()")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @Operation(summary = "Create a reservation")
    @PostMapping
    public ResponseEntity<BookingDtos.ReservationDto> create(
            @Valid @RequestBody BookingDtos.CreateReservationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.create(request));
    }

    @Operation(summary = "List the current user's reservations")
    @GetMapping("/mine")
    public List<BookingDtos.ReservationDto> mine() {
        return bookingService.listMine();
    }

    @Operation(summary = "Get a reservation")
    @GetMapping("/{id}")
    public BookingDtos.ReservationDto get(@PathVariable Long id) {
        return bookingService.get(id);
    }

    @Operation(summary = "List reservations for a business")
    @GetMapping("/business/{businessId}")
    public List<BookingDtos.ReservationDto> forBusiness(@PathVariable Long businessId) {
        return bookingService.listForBusiness(businessId);
    }

    @Operation(summary = "Confirm a reservation after manual settlement")
    @PutMapping("/{id}/confirm")
    public BookingDtos.ReservationDto confirm(@PathVariable Long id) {
        return bookingService.confirm(id);
    }

    @Operation(summary = "Cancel a reservation")
    @PutMapping("/{id}/cancel")
    public BookingDtos.ReservationDto cancel(@PathVariable Long id,
                                             @RequestBody(required = false) BookingDtos.CancelRequest request) {
        return bookingService.cancel(id, request == null ? null : request.reason());
    }

    @Operation(summary = "Create a booking request")
    @PostMapping("/requests")
    public ResponseEntity<BookingDtos.BookingRequestDto> createRequest(
            @Valid @RequestBody BookingDtos.CreateBookingRequestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createRequest(request));
    }

    @Operation(summary = "List the current user's booking requests")
    @GetMapping("/requests/mine")
    public List<BookingDtos.BookingRequestDto> myRequests() {
        return bookingService.myRequests();
    }

    @Operation(summary = "List booking requests for a business")
    @GetMapping("/requests/business/{businessId}")
    public List<BookingDtos.BookingRequestDto> requestsForBusiness(@PathVariable Long businessId) {
        return bookingService.requestsForBusiness(businessId);
    }

    @Operation(summary = "Respond to a booking request")
    @PutMapping("/requests/{requestId}/respond")
    public BookingDtos.BookingRequestDto respond(@PathVariable Long requestId,
                                                 @Valid @RequestBody BookingDtos.RespondBookingRequest response) {
        return bookingService.respondToRequest(requestId, response);
    }
}
