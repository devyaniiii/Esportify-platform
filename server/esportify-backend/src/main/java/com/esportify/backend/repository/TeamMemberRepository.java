package com.esportify.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.esportify.backend.entity.TeamMember;

@Repository
public interface TeamMemberRepository
        extends JpaRepository<TeamMember, Long> {

    List<TeamMember> findByTeamId(Long teamId);

    @Query(value = "SELECT COUNT(*) FROM TEAM_MEMBERS "
            + "WHERE TEAM_ID = :teamId "
            + "AND BGMI_ID = :bgmiId",
            nativeQuery = true)
    long countExistingMember(
            @Param("teamId") Long teamId,
            @Param("bgmiId") String bgmiId);

}