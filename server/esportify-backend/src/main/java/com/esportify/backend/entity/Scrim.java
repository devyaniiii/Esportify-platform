package com.esportify.backend.entity;

import com.esportify.backend.util.ListText;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "scrims")
public class Scrim {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "scrim_seq")
    @SequenceGenerator(name = "scrim_seq", sequenceName = "SCRIMS_SEQ", allocationSize = 1)
    private Long id;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "organizer", nullable = false, length = 100)
    private String organizer;

    /** Comma-free list of maps stored in one column, e.g. "Erangel||Miramar". First one is the main map. */
    @Column(name = "map_list", nullable = false, length = 300)
    private String maps;

    /** Solo / Duo / Squad */
    @Column(name = "game_mode", nullable = false, length = 20)
    private String mode;

    /** TPP / FPP */
    @Column(name = "perspective", nullable = false, length = 10)
    private String perspective = "TPP";

    @Column(name = "fee", nullable = false)
    private Integer fee = 0;

    @Column(name = "prize", nullable = false)
    private Integer prize = 0;

    @Column(name = "total_slots", nullable = false)
    private Integer slots;

    @Column(name = "filled_slots", nullable = false)
    private Integer filled = 0;

    @Column(name = "scrim_date", nullable = false)
    private LocalDate date;

    @Column(name = "scrim_time", nullable = false)
    @Convert(converter = com.esportify.backend.util.OracleTimeConverter.class)
    private LocalTime time;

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

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getOrganizer() { return organizer; }
    public void setOrganizer(String organizer) { this.organizer = organizer; }
    public String getMaps() { return maps; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public String getPerspective() { return perspective; }
    public void setPerspective(String perspective) { this.perspective = perspective; }
    public Integer getFee() { return fee; }
    public void setFee(Integer fee) { this.fee = fee; }
    public Integer getPrize() { return prize; }
    public void setPrize(Integer prize) { this.prize = prize; }
    public Integer getSlots() { return slots; }
    public void setSlots(Integer slots) { this.slots = slots; }
    public Integer getFilled() { return filled; }
    public void setFilled(Integer filled) { this.filled = filled; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
