package com.esportify.backend.entity;

import com.esportify.backend.enums.TournamentStatus;
import com.esportify.backend.util.ListText;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "tournaments")
public class Tournament {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tournament_seq")
    @SequenceGenerator(name = "tournament_seq", sequenceName = "TOURNAMENTS_SEQ", allocationSize = 1)
    private Long id;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "organizer", nullable = false, length = 100)
    private String organizer;

    @Column(name = "game", nullable = false, length = 50)
    private String game = "BGMI";

    /** Solo / Duo / Squad */
    @Column(name = "game_mode", nullable = false, length = 20)
    private String mode;

    /** TPP / FPP */
    @Column(name = "perspective", nullable = false, length = 10)
    private String perspective = "TPP";

    @Column(name = "map_list", nullable = false, length = 300)
    private String maps;

    @Column(name = "entry_fee", nullable = false)
    private Integer entryFee = 0;

    @Column(name = "prize", nullable = false)
    private Integer prize = 0;

    @Column(name = "total_slots", nullable = false)
    private Integer slots;

    @Column(name = "filled_slots", nullable = false)
    private Integer filled = 0;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "start_time", nullable = false)
    @Convert(converter = com.esportify.backend.util.OracleTimeConverter.class)
    private LocalTime time;

    @Column(name = "description", length = 2000)
    private String description;

    /** Rules joined in one column (see ListText). */
    @Column(name = "rules_text", length = 3000)
    private String rules;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TournamentStatus status = TournamentStatus.UPCOMING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }

    @PreUpdate
    void onUpdate() { updatedAt = LocalDateTime.now(); }

    public List<String> getMapList() { return ListText.split(maps); }
    public void setMapList(List<String> list) { this.maps = ListText.join(list); }
    public String getMainMap() { List<String> l = getMapList(); return l.isEmpty() ? null : l.get(0); }
    public List<String> getRuleList() { return ListText.split(rules); }
    public void setRuleList(List<String> list) { this.rules = ListText.join(list); }
    public String getFormat() { return mode + " · " + perspective; }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getOrganizer() { return organizer; }
    public void setOrganizer(String organizer) { this.organizer = organizer; }
    public String getGame() { return game; }
    public void setGame(String game) { this.game = game; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public String getPerspective() { return perspective; }
    public void setPerspective(String perspective) { this.perspective = perspective; }
    public String getMaps() { return maps; }
    public Integer getEntryFee() { return entryFee; }
    public void setEntryFee(Integer entryFee) { this.entryFee = entryFee; }
    public Integer getPrize() { return prize; }
    public void setPrize(Integer prize) { this.prize = prize; }
    public Integer getSlots() { return slots; }
    public void setSlots(Integer slots) { this.slots = slots; }
    public Integer getFilled() { return filled; }
    public void setFilled(Integer filled) { this.filled = filled; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getRules() { return rules; }
    public TournamentStatus getStatus() { return status; }
    public void setStatus(TournamentStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
