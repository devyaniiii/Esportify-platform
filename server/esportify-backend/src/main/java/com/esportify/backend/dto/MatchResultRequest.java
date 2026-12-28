package com.esportify.backend.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class MatchResultRequest {

    @NotNull(message = "Team ID is required")
    @Positive(message = "Team ID must be positive")
    private Long teamId;

    @Positive(message = "Scrim ID must be positive")
    private Long scrimId;

    @Positive(message = "Tournament ID must be positive")
    private Long tournamentId;

    @NotNull(message = "Match number is required")
    @Positive(message = "Match number must be positive")
    private Integer matchNumber;

    @NotNull(message = "Placement is required")
    @Positive(message = "Placement must be positive")
    private Integer placement;

    @NotNull(message = "Kills are required")
    @PositiveOrZero(message = "Kills cannot be negative")
    private Integer kills;

    @AssertTrue(message =
        "Provide either scrimId or tournamentId, but not both")
    public boolean isValidEvent() {
        return (scrimId != null) != (tournamentId != null);
    }
}