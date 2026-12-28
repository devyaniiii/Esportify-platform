package com.esportify.backend.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record TournamentRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 100) String organizer,
        @Size(max = 50) String game,
        @NotBlank @Pattern(regexp = "(?i)solo|duo|squad", message = "mode must be Solo, Duo or Squad") String mode,
        @Pattern(regexp = "(?i)tpp|fpp", message = "perspective must be TPP or FPP") String perspective,
        @NotEmpty List<@NotBlank String> maps,
        @NotNull @Min(0) Integer entryFee,
        @NotNull @Min(0) Integer prize,
        @NotNull @Min(1) @Max(1000) Integer slots,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotNull LocalTime time,
        @Size(max = 2000) String description,
        List<@NotBlank String> rules
) {}
