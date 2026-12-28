package com.esportify.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "TEAM_MEMBERS")
@Getter
@Setter
@NoArgsConstructor
public class TeamMember {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "member_seq"
    )
    @SequenceGenerator(
        name = "member_seq",
        sequenceName = "TEAM_MEMBERS_SEQ",
        allocationSize = 1
    )
    @Column(name = "MEMBER_ID")
    private Long memberId;

    @Column(name = "TEAM_ID", nullable = false)
    private Long teamId;

    @Column(name = "PLAYER_NAME", nullable = false, length = 100)
    private String playerName;

    @Column(name = "BGMI_ID", nullable = false, length = 30)
    private String bgmiId;

    @Column(name = "PLAYER_ROLE", nullable = false, length = 30)
    private String playerRole = "PLAYER";

    @Column(name = "JOINED_AT")
    private LocalDateTime joinedAt = LocalDateTime.now();

}