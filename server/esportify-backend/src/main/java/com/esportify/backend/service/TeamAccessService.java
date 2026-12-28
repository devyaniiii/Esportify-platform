package com.esportify.backend.service;

import com.esportify.backend.entity.Team;
import com.esportify.backend.entity.User;
import com.esportify.backend.repository.TeamRepository;
import com.esportify.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TeamAccessService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;

    // Get logged-in user
    public User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                     instanceof UserDetails userDetails)) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first"
            );
        }

        return userRepository
                .findByEmail(userDetails.getUsername())
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not found"
                    )
                );
    }

    // Get logged-in user ID
    public Long getCurrentUserId() {

        return getCurrentUser().getId();
    }

    // Verify team ownership
    public Team getOwnedTeam(Long teamId) {

        Long userId = getCurrentUserId();

        return teamRepository
                .findByTeamIdAndOwnerUserId(teamId, userId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Team not found or access denied"
                    )
                );
    }
}