package com.esportify.backend.dto;

import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public class LeaderboardResponse {

    private Integer rank;

    private Long teamId;

    private String teamName;

    private Long matchesPlayed;

    private Long totalKills;

    private Long placementPoints;

    private Long killPoints;

    private Long totalPoints;
}