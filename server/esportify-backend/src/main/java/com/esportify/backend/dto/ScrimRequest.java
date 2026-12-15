package com.esportify.backend.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record ScrimRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 100) String organizer,
        @NotEmpty List<@NotBlank String> maps,
        @NotBlank @Pattern(regexp = "(?i)solo|duo|squad", message = "mode must be Solo, Duo or Squad") String mode,
        @Pattern(regexp = "(?i)tpp|fpp", message = "perspective must be TPP or FPP") String perspective,
        @NotNull @Min(0) Integer fee,
        @NotNull @Min(0) Integer prize,
        @NotNull @Min(1) @Max(1000) Integer slots,
        @NotNull LocalDate date,
        @NotNull LocalTime time
) {}
