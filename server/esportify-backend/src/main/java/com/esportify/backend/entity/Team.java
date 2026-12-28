package com.esportify.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "TEAMS")
@Getter
@Setter
@NoArgsConstructor
public class Team {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "team_seq"
    )
    @SequenceGenerator(
        name = "team_seq",
        sequenceName = "TEAMS_SEQ",
        allocationSize = 1
    )
    @Column(name = "TEAM_ID")
    private Long teamId;
    
    @Column(
    	    name = "OWNER_USER_ID",
    	    nullable = false,
    	    updatable = false
    	)
    	private Long ownerUserId;

    @Column(name = "TEAM_NAME", nullable = false, length = 100)
    private String teamName;

    @Column(name = "CAPTAIN_NAME", nullable = false, length = 100)
    private String captainName;

    @Column(name = "CAPTAIN_BGMI_ID", nullable = false, length = 30)
    private String captainBgmiId;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    @Column(name = "STATUS", nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt = LocalDateTime.now();

}