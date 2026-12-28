package com.esportify.backend.controller;

import com.esportify.backend.dto.TournamentRegistrationRequest;
import com.esportify.backend.dto.TournamentRegistrationResponse;
import com.esportify.backend.service.TournamentRegistrationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tournament-registrations")
@RequiredArgsConstructor
public class TournamentRegistrationController {

    private final TournamentRegistrationService registrationService;

    // 1. Register team
    @PostMapping
    public ResponseEntity<TournamentRegistrationResponse>
            registerTeam(
                    @Valid @RequestBody
                    TournamentRegistrationRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(registrationService.registerTeam(request));
    }

    // 2. Get registration details
    @GetMapping("/{registrationId}")
    public ResponseEntity<TournamentRegistrationResponse>
            getRegistration(
                    @PathVariable("registrationId")
                    Long registrationId) {

        return ResponseEntity.ok(
                registrationService
                        .getRegistrationById(registrationId)
        );
    }

    // 3. Get team registration history
    @GetMapping("/team/{teamId}")
    public ResponseEntity<List<TournamentRegistrationResponse>>
            getTeamRegistrations(
                    @PathVariable("teamId") Long teamId) {

        return ResponseEntity.ok(
                registrationService
                        .getTeamRegistrations(teamId)
        );
    }

    // 4. Cancel registration
    @PatchMapping("/{registrationId}/cancel")
    public ResponseEntity<TournamentRegistrationResponse>
            cancelRegistration(
                    @PathVariable("registrationId")
                    Long registrationId) {

        return ResponseEntity.ok(
                registrationService
                        .cancelRegistration(registrationId)
        );
    }
}