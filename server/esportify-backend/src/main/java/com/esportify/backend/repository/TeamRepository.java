package com.esportify.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.esportify.backend.entity.Team;

@Repository
public interface TeamRepository
        extends JpaRepository<Team, Long> {

    List<Team> findByOwnerUserId(Long ownerUserId);

    Optional<Team> findByTeamIdAndOwnerUserId(
            Long teamId,
            Long ownerUserId
    );

    boolean existsByTeamIdAndOwnerUserId(
            Long teamId,
            Long ownerUserId
    );
}