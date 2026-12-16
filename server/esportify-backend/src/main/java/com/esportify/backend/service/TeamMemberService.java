package com.esportify.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.esportify.backend.dto.TeamMemberRequest;
import com.esportify.backend.entity.Team;
import com.esportify.backend.entity.TeamMember;
import com.esportify.backend.repository.TeamMemberRepository;
import com.esportify.backend.repository.TeamRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TeamMemberService {

    private final TeamMemberRepository memberRepository;
    private final TeamRepository teamRepository;

    // 1. Find Team
    private Team getTeam(Long teamId) {

        return teamRepository.findById(teamId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Team not found"
                    )
                );
    }

    // 2. Check Active Team
    private Team getActiveTeam(Long teamId) {

        Team team = getTeam(teamId);

        if (!"ACTIVE".equals(team.getStatus())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Team is inactive"
            );
        }

        return team;
    }

    // 3. Find Team Member
    private TeamMember getMember(
            Long teamId, Long memberId) {

        TeamMember member = memberRepository
                .findById(memberId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Member not found"
                    )
                );

        if (!member.getTeamId().equals(teamId)) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Member does not belong to this team"
            );
        }

        return member;
    }

    // 4. Validate BGMI ID
    private void validateBgmiId(
            Team team, String bgmiId) {

        if (bgmiId.equals(team.getCaptainBgmiId().trim())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Player is already the team captain"
            );
        }

        if (memberRepository.countExistingMember(
                team.getTeamId(), bgmiId) > 0) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Player already exists in this team"
            );
        }
    }

    // 5. Set Player Role
    private void updateRole(
            TeamMember member, String role) {

        if (role != null && !role.isBlank()) {

            if ("CAPTAIN".equalsIgnoreCase(role.trim())) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Use the change captain API"
                );
            }

            member.setPlayerRole(role.trim());
        }
    }

    // 6. Add Team Member
    @Transactional
    public TeamMember addMember(
            Long teamId, TeamMemberRequest request) {

        Team team = getActiveTeam(teamId);

        String bgmiId = request.getBgmiId().trim();

        validateBgmiId(team, bgmiId);

        TeamMember member = new TeamMember();

        member.setTeamId(teamId);
        member.setPlayerName(request.getPlayerName().trim());
        member.setBgmiId(bgmiId);

        updateRole(member, request.getPlayerRole());

        return memberRepository.save(member);
    }

    // 7. Get All Team Members
    public List<TeamMember> getTeamMembers(Long teamId) {

        getTeam(teamId);

        return memberRepository.findByTeamId(teamId);
    }

    // 8. Update Team Member
    @Transactional
    public TeamMember updateMember(
            Long teamId,
            Long memberId,
            TeamMemberRequest request) {

        Team team = getActiveTeam(teamId);

        TeamMember member = getMember(teamId, memberId);

        String bgmiId = request.getBgmiId().trim();

        if (!bgmiId.equals(member.getBgmiId())) {

            validateBgmiId(team, bgmiId);
        }

        member.setPlayerName(request.getPlayerName().trim());
        member.setBgmiId(bgmiId);

        updateRole(member, request.getPlayerRole());

        return memberRepository.save(member);
    }

    // 9. Remove Team Member
    @Transactional
    public void removeMember(
            Long teamId, Long memberId) {

        getActiveTeam(teamId);

        TeamMember member = getMember(teamId, memberId);

        memberRepository.delete(member);
    }

    // 10. Change Team Captain
    @Transactional
    public Team changeCaptain(
            Long teamId, Long memberId) {

        Team team = getActiveTeam(teamId);

        TeamMember newCaptain = getMember(teamId, memberId);

        String oldCaptainName = team.getCaptainName();
        String oldCaptainBgmiId = team.getCaptainBgmiId().trim();

        if (memberRepository.countExistingMember(
                teamId, oldCaptainBgmiId) > 0) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Current captain already exists in members"
            );
        }

        team.setCaptainName(newCaptain.getPlayerName());
        team.setCaptainBgmiId(newCaptain.getBgmiId());

        memberRepository.delete(newCaptain);
        memberRepository.flush();

        TeamMember oldCaptain = new TeamMember();

        oldCaptain.setTeamId(teamId);
        oldCaptain.setPlayerName(oldCaptainName);
        oldCaptain.setBgmiId(oldCaptainBgmiId);
        oldCaptain.setPlayerRole("PLAYER");

        memberRepository.save(oldCaptain);

        return teamRepository.save(team);
    }
}