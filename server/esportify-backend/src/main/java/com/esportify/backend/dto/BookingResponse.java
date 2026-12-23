package com.esportify.backend.dto;

import lombok.Getter;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class BookingResponse {

    private Long bookingId;

    private Long teamId;

    private Long scrimId;

    private String status;

    private LocalDateTime bookedAt;

    private LocalDateTime cancelledAt;

    private String message;
}