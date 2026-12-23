package com.esportify.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "BOOKINGS")
@Getter
@Setter
@NoArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "booking_seq"
    )
    @SequenceGenerator(
        name = "booking_seq",
        sequenceName = "BOOKINGS_SEQ",
        allocationSize = 1
    )
    @Column(name = "BOOKING_ID")
    private Long bookingId;

    @Column(name = "TEAM_ID", nullable = false)
    private Long teamId;

    @Column(name = "SCRIM_ID", nullable = false)
    private Long scrimId;

    @Column(name = "STATUS", nullable = false, length = 20)
    private String status = "CONFIRMED";

    @Column(name = "BOOKED_AT", nullable = false)
    private LocalDateTime bookedAt = LocalDateTime.now();

    @Column(name = "CANCELLED_AT")
    private LocalDateTime cancelledAt;
}