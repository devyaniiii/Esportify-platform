package com.esportify.backend.repository;

import com.esportify.backend.entity.TournamentRegistration;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TournamentRegistrationRepository
        extends JpaRepository<TournamentRegistration, Long> {

    boolean existsByTeamIdAndTournamentIdAndStatus(
            Long teamId,
            Long tournamentId,
            String status
    );

    List<TournamentRegistration>
        findByTeamIdOrderByRegisteredAtDesc(Long teamId);

    List<TournamentRegistration>
        findByTournamentIdAndStatus(
                Long tournamentId,
                String status
        );

    @Query("SELECT r.tournamentId " +
           "FROM TournamentRegistration r " +
           "WHERE r.registrationId = :registrationId")
    Optional<Long> findTournamentIdByRegistrationId(
            @Param("registrationId") Long registrationId
    );
}