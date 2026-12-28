package com.esportify.backend.controller;

import com.esportify.backend.dto.BookingRequest;
import com.esportify.backend.dto.BookingResponse;
import com.esportify.backend.service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    // 1. Create a new booking
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody BookingRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bookingService.createBooking(request));
    }

    // 2. Get booking details
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getBooking(
            @PathVariable("bookingId") Long bookingId) {

        return ResponseEntity.ok(
                bookingService.getBookingById(bookingId)
        );
    }

    // 3. Get team booking history
    @GetMapping("/team/{teamId}")
    public ResponseEntity<List<BookingResponse>> getTeamBookings(
            @PathVariable("teamId") Long teamId) {

        return ResponseEntity.ok(
                bookingService.getTeamBookings(teamId)
        );
    }

    // 4. Cancel booking
    @PatchMapping("/{bookingId}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable("bookingId") Long bookingId) {

        return ResponseEntity.ok(
                bookingService.cancelBooking(bookingId)
        );
    }
}