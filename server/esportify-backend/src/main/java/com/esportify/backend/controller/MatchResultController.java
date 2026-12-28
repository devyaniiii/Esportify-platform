package com.esportify.backend.controller;

import com.esportify.backend.dto.MatchResultRequest;
import com.esportify.backend.dto.MatchResultResponse;
import com.esportify.backend.dto.LeaderboardResponse;
import com.esportify.backend.service.MatchResultService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/results")
@RequiredArgsConstructor
public class MatchResultController {

    private final MatchResultService matchResultService;

    // 1. Submit match result
    @PostMapping
    public ResponseEntity<MatchResultResponse> submitResult(
            @Valid @RequestBody MatchResultRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(matchResultService.submitResult(request));
    }

    // 2. Get result by ID
    @GetMapping("/{resultId}")
    public ResponseEntity<MatchResultResponse> getResultById(
            @PathVariable("resultId") Long resultId) {

        return ResponseEntity.ok(
                matchResultService.getResultById(resultId)
        );
    }

    // 3. Get team match history
    @GetMapping("/team/{teamId}")
    public ResponseEntity<List<MatchResultResponse>>
            getTeamResults(
                    @PathVariable("teamId") Long teamId) {

        return ResponseEntity.ok(
                matchResultService.getTeamResults(teamId)
        );
    }

    // 4. Get scrim leaderboard
    @GetMapping("/scrim/{scrimId}/leaderboard")
    public ResponseEntity<List<LeaderboardResponse>>
            getScrimLeaderboard(
                    @PathVariable("scrimId") Long scrimId) {

        return ResponseEntity.ok(
                matchResultService
                        .getScrimLeaderboard(scrimId)
        );
    }

    // 5. Get tournament leaderboard
    @GetMapping("/tournament/{tournamentId}/leaderboard")
    public ResponseEntity<List<LeaderboardResponse>>
            getTournamentLeaderboard(
                    @PathVariable("tournamentId")
                    Long tournamentId) {

        return ResponseEntity.ok(
                matchResultService
                        .getTournamentLeaderboard(tournamentId)
        );
    }
}