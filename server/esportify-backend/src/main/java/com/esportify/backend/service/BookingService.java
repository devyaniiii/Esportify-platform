package com.esportify.backend.service;

import com.esportify.backend.dto.BookingRequest;
import com.esportify.backend.dto.BookingResponse;
import com.esportify.backend.entity.Booking;
import com.esportify.backend.entity.Team;
import com.esportify.backend.repository.BookingRepository;
import com.esportify.backend.repository.TeamRepository;
import com.esportify.backend.repository.ScrimRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TeamRepository teamRepository;
    private final ScrimRepository scrimRepository;
    private final ScrimService scrimService;

    // 1. Create scrim booking
    @Transactional
    public BookingResponse createBooking(BookingRequest request) {

        Long teamId = request.getTeamId();
        Long scrimId = request.getScrimId();

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Team not found"
                ));

        if (!"ACTIVE".equalsIgnoreCase(team.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only active teams can book scrims"
            );
        }

        // Lock the scrim before checking duplicate bookings
        lockScrim(scrimId);

        boolean alreadyBooked =
                bookingRepository.existsByTeamIdAndScrimIdAndStatus(
                        teamId,
                        scrimId,
                        "CONFIRMED"
                );

        if (alreadyBooked) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Team has already booked this scrim"
            );
        }

        // Reuse Person 2's existing slot management
        scrimService.reserveSlot(scrimId);

        Booking booking = new Booking();

        booking.setTeamId(teamId);
        booking.setScrimId(scrimId);
        booking.setStatus("CONFIRMED");
        booking.setBookedAt(LocalDateTime.now());

        Booking savedBooking =
                bookingRepository.save(booking);

        return toResponse(
                savedBooking,
                "Booking confirmed successfully"
        );
    }

    // 2. Get booking by ID
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long bookingId) {

        Booking booking = findBooking(bookingId);

        return toResponse(
                booking,
                "Booking details retrieved"
        );
    }

    // 3. Get team booking history
    @Transactional(readOnly = true)
    public List<BookingResponse> getTeamBookings(Long teamId) {

        if (!teamRepository.existsById(teamId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Team not found"
            );
        }

        return bookingRepository
                .findByTeamIdOrderByBookedAtDesc(teamId)
                .stream()
                .map(booking -> toResponse(
                        booking,
                        "Booking details"
                ))
                .toList();
    }

    // 4. Cancel a booking
    @Transactional
    public BookingResponse cancelBooking(Long bookingId) {

        Long scrimId = bookingRepository
                .findScrimIdByBookingId(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"
                ));

        // Lock the scrim before reading booking status
        lockScrim(scrimId);

        Booking booking = findBooking(bookingId);

        if ("CANCELLED".equals(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Booking is already cancelled"
            );
        }

        // Reuse Person 2's existing slot release method
        scrimService.releaseSlot(scrimId);

        booking.setStatus("CANCELLED");
        booking.setCancelledAt(LocalDateTime.now());

        Booking updatedBooking =
                bookingRepository.save(booking);

        return toResponse(
                updatedBooking,
                "Booking cancelled successfully"
        );
    }

    // Helper: lock a scrim
    private void lockScrim(Long scrimId) {

        scrimRepository.findForUpdate(scrimId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Scrim not found"
                ));
    }

    // Helper: find booking
    private Booking findBooking(Long bookingId) {

        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"
                ));
    }

    // Helper: convert entity to response DTO
    private BookingResponse toResponse(
            Booking booking,
            String message
    ) {

        return new BookingResponse(
                booking.getBookingId(),
                booking.getTeamId(),
                booking.getScrimId(),
                booking.getStatus(),
                booking.getBookedAt(),
                booking.getCancelledAt(),
                message
        );
    }
}