package com.precisionautocare.booking.controller;

import com.precisionautocare.booking.dto.CreateBookingRequest;
import com.precisionautocare.booking.dto.UpdateBookingStatusRequest;
import com.precisionautocare.booking.entity.Booking;
import com.precisionautocare.booking.service.BookingService;
import com.precisionautocare.common.security.JwtPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<Booking> createBooking(
            @Valid @RequestBody CreateBookingRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.createBooking(request, principal));
    }

    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings(@AuthenticationPrincipal JwtPrincipal principal) {
        return ResponseEntity.ok(bookingService.getBookingsForUser(principal));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        return ResponseEntity.ok(bookingService.getBookingById(id, principal));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Booking> updateBookingStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBookingStatusRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        return ResponseEntity.ok(bookingService.updateStatus(id, request.status(), principal));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        bookingService.deleteBooking(id, principal);
        return ResponseEntity.noContent().build();
    }
}
