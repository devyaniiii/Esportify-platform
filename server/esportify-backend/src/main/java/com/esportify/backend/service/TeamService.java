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

    // 1. Create Team
    @Transactional
    public Team createTeam(TeamRequest request) {

        Team team = new Team();

        team.setTeamName(request.getTeamName());
        team.setCaptainName(request.getCaptainName());
        team.setCaptainBgmiId(request.getCaptainBgmiId());
        team.setDescription(request.getDescription());
        team.setStatus("ACTIVE");

        return teamRepository.save(team);
    }

    // 2. Get All Teams
    public List<Team> getAllTeams() {

        return teamRepository.findAll();
    }

    // 3. Get Team By ID
    public Team getTeamById(Long teamId) {

        return teamRepository.findById(teamId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Team not found"
                    )
                );
    }

    // 4. Update Team
    @Transactional
    public Team updateTeam(
            Long teamId, TeamRequest request) {

        Team team = getTeamById(teamId);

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

    // 5. Deactivate Team
    @Transactional
    public void deactivateTeam(Long teamId) {

        Team team = getTeamById(teamId);

        team.setStatus("INACTIVE");

        teamRepository.save(team);
    }
}