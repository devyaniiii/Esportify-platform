package com.esportify.backend.dto;

import jakarta.validation.constraints.NotBlank;

/** Body for PATCH /{id}/status  ->  { "status": "Live" }  (Upcoming | Live | Completed) */
public record StatusUpdateRequest(@NotBlank String status) {}
