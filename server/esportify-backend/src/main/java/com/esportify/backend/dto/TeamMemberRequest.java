package com.esportify.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class TeamMemberRequest {

    @NotBlank(message = "Player name is required")
    @Size(max = 100)
    private String playerName;

    @NotBlank(message = "BGMI ID is required")
    @Size(max = 30)
    private String bgmiId;

    @Size(max = 30)
    private String playerRole;

}