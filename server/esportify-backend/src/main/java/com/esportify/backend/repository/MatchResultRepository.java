package com.esportify.backend.repository;

import com.esportify.backend.entity.MatchResult;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatchResultRepository
        extends JpaRepository<MatchResult, Long> {

    // Check duplicate scrim results
    boolean existsByTeamIdAndScrimIdAndMatchNumber(
            Long teamId,
            Long scrimId,
            Integer matchNumber
    );

    // Check duplicate tournament results
    boolean existsByTeamIdAndTournamentIdAndMatchNumber(
            Long teamId,
            Long tournamentId,
            Integer matchNumber
    );

    // Get team result history
    List<MatchResult> findByTeamIdOrderByCreatedAtDesc(
            Long teamId
    );

    // Get all scrim results
    List<MatchResult> findByScrimId(
            Long scrimId
    );

    // Get all tournament results
    List<MatchResult> findByTournamentId(
            Long tournamentId
    );

    // Get results of a particular scrim match
    List<MatchResult>
    findByScrimIdAndMatchNumberOrderByPlacementAsc(
            Long scrimId,
            Integer matchNumber
    );

    // Get results of a particular tournament match
    List<MatchResult>
    findByTournamentIdAndMatchNumberOrderByPlacementAsc(
            Long tournamentId,
            Integer matchNumber
    );
}