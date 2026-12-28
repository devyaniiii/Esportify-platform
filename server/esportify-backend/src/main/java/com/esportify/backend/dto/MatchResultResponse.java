package com.esportify.backend.dto;

import lombok.Getter;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class MatchResultResponse {

    private Long resultId;

    private Long teamId;

    private String teamName;

    private Long scrimId;

    private Long tournamentId;

    private Integer matchNumber;

    private Integer placement;

    private Integer kills;

    private Integer placementPoints;

    private Integer killPoints;

    private Integer totalPoints;

    private LocalDateTime createdAt;

    private String message;
}