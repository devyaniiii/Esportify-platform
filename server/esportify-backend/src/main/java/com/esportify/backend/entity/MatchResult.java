package com.esportify.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "MATCH_RESULTS")
@Getter
@Setter
@NoArgsConstructor
public class MatchResult {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "match_result_seq"
    )
    @SequenceGenerator(
        name = "match_result_seq",
        sequenceName = "MATCH_RESULTS_SEQ",
        allocationSize = 1
    )
    @Column(name = "RESULT_ID")
    private Long resultId;

    @Column(name = "TEAM_ID", nullable = false)
    private Long teamId;

    @Column(name = "SCRIM_ID")
    private Long scrimId;

    @Column(name = "TOURNAMENT_ID")
    private Long tournamentId;

    @Column(name = "MATCH_NUMBER", nullable = false)
    private Integer matchNumber;

    @Column(name = "PLACEMENT", nullable = false)
    private Integer placement;

    @Column(name = "KILLS", nullable = false)
    private Integer kills;

    @Column(name = "PLACEMENT_POINTS", nullable = false)
    private Integer placementPoints;

    @Column(name = "KILL_POINTS", nullable = false)
    private Integer killPoints;

    @Column(name = "TOTAL_POINTS", nullable = false)
    private Integer totalPoints;

    @Column(name = "CREATED_AT", nullable = false,
            updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}