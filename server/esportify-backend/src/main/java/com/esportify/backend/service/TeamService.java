package com.esportify.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.esportify.backend.dto.TeamRequest;
import com.esportify.backend.entity.Team;
import com.esportify.backend.repository.TeamRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamAccessService teamAccessService;

    // 1. Create Team
    @Transactional
    public Team createTeam(TeamRequest request) {

        Team team = new Team();

        team.setOwnerUserId(
            teamAccessService.getCurrentUserId()
        );

        team.setTeamName(request.getTeamName());
        team.setCaptainName(request.getCaptainName());
        team.setCaptainBgmiId(request.getCaptainBgmiId());
        team.setDescription(request.getDescription());
        team.setStatus("ACTIVE");

        return teamRepository.save(team);
    }

    // 2. Get My Teams
    @Transactional(readOnly = true)
    public List<Team> getAllTeams() {

        Long userId =
                teamAccessService.getCurrentUserId();

        return teamRepository.findByOwnerUserId(userId);
    }

    // 3. Get My Team By ID
    @Transactional(readOnly = true)
    public Team getTeamById(Long teamId) {

        return teamAccessService.getOwnedTeam(teamId);
    }

    // 4. Update My Team
    @Transactional
    public Team updateTeam(
            Long teamId,
            TeamRequest request) {

        Team team =
                teamAccessService.getOwnedTeam(teamId);

        if (!team.getCaptainBgmiId().trim()
                .equals(request.getCaptainBgmiId().trim())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Use the change captain API"
            );
        }

        team.setTeamName(request.getTeamName());
        team.setCaptainName(request.getCaptainName());
        team.setDescription(request.getDescription());

        return teamRepository.save(team);
    }

    // 5. Deactivate My Team
    @Transactional
    public void deactivateTeam(Long teamId) {

        Team team =
                teamAccessService.getOwnedTeam(teamId);

        team.setStatus("INACTIVE");

        teamRepository.save(team);
    }
}