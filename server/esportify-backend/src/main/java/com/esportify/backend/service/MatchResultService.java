package com.esportify.backend.service;

import com.esportify.backend.dto.MatchResultRequest;
import com.esportify.backend.dto.MatchResultResponse;
import com.esportify.backend.dto.LeaderboardResponse;

import com.esportify.backend.entity.MatchResult;
import com.esportify.backend.entity.Team;
import com.esportify.backend.entity.Scrim;
import com.esportify.backend.entity.Tournament;
import com.esportify.backend.enums.TournamentStatus;

import com.esportify.backend.repository.MatchResultRepository;
import com.esportify.backend.repository.TeamRepository;
import com.esportify.backend.repository.ScrimRepository;
import com.esportify.backend.repository.TournamentRepository;
import com.esportify.backend.repository.BookingRepository;
import com.esportify.backend.repository.TournamentRegistrationRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Validated
@RequiredArgsConstructor
public class MatchResultService {

    private final MatchResultRepository resultRepository;
    private final TeamRepository teamRepository;
    private final ScrimRepository scrimRepository;
    private final TournamentRepository tournamentRepository;
    private final BookingRepository bookingRepository;

    private final TournamentRegistrationRepository
            registrationRepository;

    // 1. Calculate placement points
    private int calculatePlacementPoints(int placement) {

        return switch (placement) {
            case 1 -> 10;
            case 2 -> 6;
            case 3 -> 5;
            case 4 -> 4;
            case 5 -> 3;
            case 6 -> 2;
            case 7, 8 -> 1;
            default -> 0;
        };
    }

    // 2. Submit match result
    @Transactional
    public MatchResultResponse submitResult(
            @Valid MatchResultRequest request) {

        Long teamId = request.getTeamId();
        Long scrimId = request.getScrimId();
        Long tournamentId = request.getTournamentId();

        Team team = findTeam(teamId);

        if (scrimId != null) {

            validateScrimResult(request);

        } else {

            validateTournamentResult(request);
        }

        int placementPoints =
                calculatePlacementPoints(request.getPlacement());

        int killPoints = request.getKills();

        if (killPoints > Integer.MAX_VALUE - placementPoints) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Kill count is too large"
            );
        }

        int totalPoints = placementPoints + killPoints;

        MatchResult result = new MatchResult();

        result.setTeamId(teamId);
        result.setScrimId(scrimId);
        result.setTournamentId(tournamentId);
        result.setMatchNumber(request.getMatchNumber());
        result.setPlacement(request.getPlacement());
        result.setKills(request.getKills());
        result.setPlacementPoints(placementPoints);
        result.setKillPoints(killPoints);
        result.setTotalPoints(totalPoints);

        MatchResult savedResult =
                resultRepository.save(result);

        return toResponse(
                savedResult,
                team.getTeamName(),
                "Match result submitted successfully"
        );
    }

    // 3. Validate scrim result
    private void validateScrimResult(
            MatchResultRequest request) {

        Long scrimId = request.getScrimId();
        Long teamId = request.getTeamId();

        Scrim scrim = scrimRepository
                .findForUpdate(scrimId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Scrim not found"
                ));

        if (EventText.now().isBefore(
                scrim.getDate().atTime(scrim.getTime()))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Scrim has not started yet"
            );
        }

        boolean booked = bookingRepository
                .existsByTeamIdAndScrimIdAndStatus(
                        teamId,
                        scrimId,
                        "CONFIRMED"
                );

        if (!booked) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Team has no confirmed scrim booking"
            );
        }

        boolean duplicate = resultRepository
                .existsByTeamIdAndScrimIdAndMatchNumber(
                        teamId,
                        scrimId,
                        request.getMatchNumber()
                );

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Scrim result already submitted"
            );
        }

        if (request.getPlacement() > scrim.getSlots()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid team placement"
            );
        }

        boolean placementTaken = resultRepository
                .findByScrimIdAndMatchNumberOrderByPlacementAsc(
                        scrimId,
                        request.getMatchNumber()
                )
                .stream()
                .anyMatch(r -> r.getPlacement()
                        .equals(request.getPlacement()));

        if (placementTaken) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Placement already assigned"
            );
        }
    }

    // 4. Validate tournament result
    private void validateTournamentResult(
            MatchResultRequest request) {

        Long tournamentId = request.getTournamentId();
        Long teamId = request.getTeamId();

        Tournament tournament = tournamentRepository
                .findForUpdate(tournamentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tournament not found"
                ));

        if (tournament.getStatus()
                == TournamentStatus.UPCOMING
                && EventText.now().isBefore(
                    tournament.getStartDate()
                        .atTime(tournament.getTime()))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tournament has not started yet"
            );
        }

        boolean registered = registrationRepository
                .existsByTeamIdAndTournamentIdAndStatus(
                        teamId,
                        tournamentId,
                        "REGISTERED"
                );

        if (!registered) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Team is not registered for this tournament"
            );
        }

        boolean duplicate = resultRepository
                .existsByTeamIdAndTournamentIdAndMatchNumber(
                        teamId,
                        tournamentId,
                        request.getMatchNumber()
                );

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tournament result already submitted"
            );
        }

        if (request.getPlacement() > tournament.getSlots()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid team placement"
            );
        }

        boolean placementTaken = resultRepository
                .findByTournamentIdAndMatchNumberOrderByPlacementAsc(
                        tournamentId,
                        request.getMatchNumber()
                )
                .stream()
                .anyMatch(r -> r.getPlacement()
                        .equals(request.getPlacement()));

        if (placementTaken) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Placement already assigned"
            );
        }
    }

    // 5. Get result by ID
    @Transactional(readOnly = true)
    public MatchResultResponse getResultById(Long resultId) {

        MatchResult result = resultRepository
                .findById(resultId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Match result not found"
                ));

        Team team = findTeam(result.getTeamId());

        return toResponse(
                result,
                team.getTeamName(),
                "Result retrieved successfully"
        );
    }

    // 6. Get team result history
    @Transactional(readOnly = true)
    public List<MatchResultResponse> getTeamResults(
            Long teamId) {

        Team team = findTeam(teamId);

        return resultRepository
                .findByTeamIdOrderByCreatedAtDesc(teamId)
                .stream()
                .map(result -> toResponse(
                        result,
                        team.getTeamName(),
                        "Team match result"
                ))
                .toList();
    }

    // 7. Get scrim leaderboard
    @Transactional(readOnly = true)
    public List<LeaderboardResponse> getScrimLeaderboard(
            Long scrimId) {

        if (!scrimRepository.existsById(scrimId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Scrim not found"
            );
        }

        List<MatchResult> results =
                resultRepository.findByScrimId(scrimId);

        return generateLeaderboard(results);
    }

    // 8. Get tournament leaderboard
    @Transactional(readOnly = true)
    public List<LeaderboardResponse> getTournamentLeaderboard(
            Long tournamentId) {

        if (!tournamentRepository.existsById(tournamentId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Tournament not found"
            );
        }

        List<MatchResult> results =
                resultRepository.findByTournamentId(tournamentId);

        return generateLeaderboard(results);
    }

    // 9. Generate leaderboard
    private List<LeaderboardResponse> generateLeaderboard(
            List<MatchResult> results) {

        Map<Long, List<MatchResult>> groupedResults =
                results.stream()
                        .collect(Collectors.groupingBy(
                                MatchResult::getTeamId
                        ));

        Map<Long, String> teamNames = teamRepository
                .findAllById(groupedResults.keySet())
                .stream()
                .collect(Collectors.toMap(
                        Team::getTeamId,
                        Team::getTeamName
                ));

        List<LeaderboardResponse> leaderboard =
                new ArrayList<>();

        for (Map.Entry<Long, List<MatchResult>> entry
                : groupedResults.entrySet()) {

            Long teamId = entry.getKey();

            List<MatchResult> teamResults =
                    entry.getValue();

            long matchesPlayed = teamResults.size();

            long totalKills = teamResults.stream()
                    .mapToLong(MatchResult::getKills)
                    .sum();

            long placementPoints = teamResults.stream()
                    .mapToLong(MatchResult::getPlacementPoints)
                    .sum();

            long killPoints = teamResults.stream()
                    .mapToLong(MatchResult::getKillPoints)
                    .sum();

            long totalPoints = teamResults.stream()
                    .mapToLong(MatchResult::getTotalPoints)
                    .sum();

            leaderboard.add(
                    new LeaderboardResponse(
                            0,
                            teamId,
                            teamNames.get(teamId),
                            matchesPlayed,
                            totalKills,
                            placementPoints,
                            killPoints,
                            totalPoints
                    )
            );
        }

        // Sort by points, then kills, then team ID
        leaderboard.sort(
                Comparator.comparing(
                        LeaderboardResponse::getTotalPoints
                ).reversed()
                .thenComparing(
                        Comparator.comparing(
                                LeaderboardResponse::getTotalKills
                        ).reversed()
                )
                .thenComparing(
                        LeaderboardResponse::getTeamId
                )
        );

        List<LeaderboardResponse> rankedLeaderboard =
                new ArrayList<>();

        int rank = 1;

        for (LeaderboardResponse row : leaderboard) {

            rankedLeaderboard.add(
                    new LeaderboardResponse(
                            rank++,
                            row.getTeamId(),
                            row.getTeamName(),
                            row.getMatchesPlayed(),
                            row.getTotalKills(),
                            row.getPlacementPoints(),
                            row.getKillPoints(),
                            row.getTotalPoints()
                    )
            );
        }

        return rankedLeaderboard;
    }

    // Helper: Find team
    private Team findTeam(Long teamId) {

        return teamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Team not found"
                ));
    }

    // Helper: Convert entity to response DTO
    private MatchResultResponse toResponse(
            MatchResult result,
            String teamName,
            String message) {

        return new MatchResultResponse(
                result.getResultId(),
                result.getTeamId(),
                teamName,
                result.getScrimId(),
                result.getTournamentId(),
                result.getMatchNumber(),
                result.getPlacement(),
                result.getKills(),
                result.getPlacementPoints(),
                result.getKillPoints(),
                result.getTotalPoints(),
                result.getCreatedAt(),
                message
        );
    }
}