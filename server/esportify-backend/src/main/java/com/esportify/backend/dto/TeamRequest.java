package com.esportify.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class TeamRequest {

    @NotBlank(message = "Team name is required")
    @Size(max = 100)
    private String teamName;

    @NotBlank(message = "Captain name is required")
    @Size(max = 100)
    private String captainName;

    @NotBlank(message = "Captain BGMI ID is required")
    @Size(max = 30)
    private String captainBgmiId;

    @Size(max = 255)
    private String description;

}