package com.esportify.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Body for PATCH /{id}/slots  ->  { "slots": 64 } */
public record SlotUpdateRequest(@NotNull @Min(1) @Max(1000) Integer slots) {}
