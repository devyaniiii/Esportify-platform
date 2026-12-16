package com.esportify.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.esportify.backend.dto.TeamMemberRequest;
import com.esportify.backend.entity.Team;
import com.esportify.backend.entity.TeamMember;
import com.esportify.backend.service.TeamMemberService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/teams/{teamId}")
@RequiredArgsConstructor
public class TeamMemberController {

    private final TeamMemberService memberService;

    // 1. Add Member
    @PostMapping("/members")
    public ResponseEntity<TeamMember> addMember(
            @PathVariable("teamId") Long teamId,
            @Valid @RequestBody TeamMemberRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(memberService.addMember(teamId, request));
    }

    // 2. Get All Members
    @GetMapping("/members")
    public ResponseEntity<List<TeamMember>> getTeamMembers(
            @PathVariable("teamId") Long teamId) {

        return ResponseEntity.ok(
                memberService.getTeamMembers(teamId)
        );
    }

    // 3. Update Member
    @PutMapping("/members/{memberId}")
    public ResponseEntity<TeamMember> updateMember(
            @PathVariable("teamId") Long teamId,
            @PathVariable("memberId") Long memberId,
            @Valid @RequestBody TeamMemberRequest request) {

        return ResponseEntity.ok(
                memberService.updateMember(
                    teamId, memberId, request
                )
        );
    }

    // 4. Remove Member
    @DeleteMapping("/members/{memberId}")
    public ResponseEntity<Map<String, String>> removeMember(
            @PathVariable("teamId") Long teamId,
            @PathVariable("memberId") Long memberId) {

        memberService.removeMember(teamId, memberId);

        return ResponseEntity.ok(
            Map.of("message", "Member removed successfully")
        );
    }

    // 5. Change Captain
    @PutMapping("/captain/{memberId}")
    public ResponseEntity<Team> changeCaptain(
            @PathVariable("teamId") Long teamId,
            @PathVariable("memberId") Long memberId) {

        return ResponseEntity.ok(
                memberService.changeCaptain(teamId, memberId)
        );
    }
}