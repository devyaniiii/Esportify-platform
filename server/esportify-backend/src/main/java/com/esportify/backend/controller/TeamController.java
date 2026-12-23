package com.esportify.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.esportify.backend.dto.TeamRequest;
import com.esportify.backend.entity.Team;
import com.esportify.backend.service.TeamService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    // 1. Create Team
    @PostMapping
    public ResponseEntity<Team> createTeam(
            @Valid @RequestBody TeamRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(teamService.createTeam(request));
    }

    // 2. Get All Teams
    @GetMapping
    public ResponseEntity<List<Team>> getAllTeams() {

        return ResponseEntity.ok(
                teamService.getAllTeams()
        );
    }

    // 3. Get Team By ID
    @GetMapping("/{teamId}")
    public ResponseEntity<Team> getTeamById(
            @PathVariable Long teamId) {

        return ResponseEntity.ok(
                teamService.getTeamById(teamId)
        );
    }

    // 4. Update Team
    @PutMapping("/{teamId}")
    public ResponseEntity<Team> updateTeam(
            @PathVariable("teamId") Long teamId,
            @Valid @RequestBody TeamRequest request) {

        return ResponseEntity.ok(
                teamService.updateTeam(teamId, request)
        );
    }
    
    // 5. Deactivate Team
    @DeleteMapping("/{teamId}")
    public ResponseEntity<Map<String, String>> deactivateTeam(
            @PathVariable Long teamId) {

        teamService.deactivateTeam(teamId);

        return ResponseEntity.ok(
            Map.of("message", "Team deactivated successfully")
        );
    }
}