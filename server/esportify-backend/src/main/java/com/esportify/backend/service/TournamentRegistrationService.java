package com.esportify.backend.service;

import com.esportify.backend.dto.TournamentRegistrationRequest;
import com.esportify.backend.dto.TournamentRegistrationResponse;
import com.esportify.backend.entity.Team;
import com.esportify.backend.entity.TournamentRegistration;
import com.esportify.backend.repository.TeamRepository;
import com.esportify.backend.repository.TournamentRepository;
import com.esportify.backend.repository.TournamentRegistrationRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TournamentRegistrationService {

    private final TournamentRegistrationRepository registrationRepository;
    private final TournamentRepository tournamentRepository;
    private final TeamRepository teamRepository;
    private final TournamentService tournamentService;

    // 1. Register team for tournament
    @Transactional
    public TournamentRegistrationResponse registerTeam(
            TournamentRegistrationRequest request) {

        Long teamId = request.getTeamId();
        Long tournamentId = request.getTournamentId();

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Team not found"
                ));

        if (!"ACTIVE".equalsIgnoreCase(team.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only active teams can register"
            );
        }

        // Lock tournament before checking registration
        lockTournament(tournamentId);

        boolean alreadyRegistered = registrationRepository
                .existsByTeamIdAndTournamentIdAndStatus(
                        teamId,
                        tournamentId,
                        "REGISTERED"
                );

        if (alreadyRegistered) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Team is already registered for this tournament"
            );
        }

        // Reuse Person 2's slot management
        tournamentService.reserveSlot(tournamentId);

        TournamentRegistration registration =
                new TournamentRegistration();

        registration.setTeamId(teamId);
        registration.setTournamentId(tournamentId);
        registration.setStatus("REGISTERED");
        registration.setRegisteredAt(LocalDateTime.now());

        TournamentRegistration savedRegistration =
                registrationRepository.save(registration);

        return toResponse(
                savedRegistration,
                "Tournament registration successful"
        );
    }

    // 2. Get registration details
    @Transactional(readOnly = true)
    public TournamentRegistrationResponse getRegistrationById(
            Long registrationId) {

        TournamentRegistration registration =
                findRegistration(registrationId);

        return toResponse(
                registration,
                "Registration details retrieved"
        );
    }

    // 3. Get team registration history
    @Transactional(readOnly = true)
    public List<TournamentRegistrationResponse>
            getTeamRegistrations(Long teamId) {

        if (!teamRepository.existsById(teamId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Team not found"
            );
        }

        return registrationRepository
                .findByTeamIdOrderByRegisteredAtDesc(teamId)
                .stream()
                .map(registration -> toResponse(
                        registration,
                        "Registration details"
                ))
                .toList();
    }

    // 4. Cancel tournament registration
    @Transactional
    public TournamentRegistrationResponse cancelRegistration(
            Long registrationId) {

        Long tournamentId = registrationRepository
                .findTournamentIdByRegistrationId(registrationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Registration not found"
                ));

        lockTournament(tournamentId);

        TournamentRegistration registration =
                findRegistration(registrationId);

        if ("CANCELLED".equals(registration.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Registration is already cancelled"
            );
        }

        // Reuse Person 2's slot release method
        tournamentService.releaseSlot(tournamentId);

        registration.setStatus("CANCELLED");
        registration.setCancelledAt(LocalDateTime.now());

        TournamentRegistration updatedRegistration =
                registrationRepository.save(registration);

        return toResponse(
                updatedRegistration,
                "Tournament registration cancelled successfully"
        );
    }

    // Helper: Lock tournament
    private void lockTournament(Long tournamentId) {

        tournamentRepository.findForUpdate(tournamentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tournament not found"
                ));
    }

    // Helper: Find registration
    private TournamentRegistration findRegistration(
            Long registrationId) {

        return registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Registration not found"
                ));
    }

    // Helper: Convert entity to response DTO
    private TournamentRegistrationResponse toResponse(
            TournamentRegistration registration,
            String message) {

        return new TournamentRegistrationResponse(
                registration.getRegistrationId(),
                registration.getTeamId(),
                registration.getTournamentId(),
                registration.getStatus(),
                registration.getRegisteredAt(),
                registration.getCancelledAt(),
                message
        );
    }
}