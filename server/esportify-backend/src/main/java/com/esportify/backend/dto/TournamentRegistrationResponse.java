package com.esportify.backend.dto;

import lombok.Getter;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class TournamentRegistrationResponse {

    private Long registrationId;

    private Long teamId;

    private Long tournamentId;

    private String status;

    private LocalDateTime registeredAt;

    private LocalDateTime cancelledAt;

    private String message;
}