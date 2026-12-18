package com.esportify.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "TOURNAMENT_REGISTRATIONS")
@Getter
@Setter
@NoArgsConstructor
public class TournamentRegistration {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "tournament_reg_seq"
    )
    @SequenceGenerator(
        name = "tournament_reg_seq",
        sequenceName = "TOURNAMENT_REG_SEQ",
        allocationSize = 1
    )
    @Column(name = "REGISTRATION_ID")
    private Long registrationId;

    @Column(name = "TEAM_ID", nullable = false)
    private Long teamId;

    @Column(name = "TOURNAMENT_ID", nullable = false)
    private Long tournamentId;

    @Column(name = "STATUS", nullable = false, length = 20)
    private String status = "REGISTERED";

    @Column(name = "REGISTERED_AT", nullable = false)
    private LocalDateTime registeredAt = LocalDateTime.now();

    @Column(name = "CANCELLED_AT")
    private LocalDateTime cancelledAt;
}