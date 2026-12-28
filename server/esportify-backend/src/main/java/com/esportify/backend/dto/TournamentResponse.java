package com.esportify.backend.dto;

import com.esportify.backend.entity.Tournament;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Same shape as the objects in the frontend's src/data/events.js (tournaments). */
public record TournamentResponse(
        String id, String title, String organizer, String game, String format,
        String mode, String perspective, String map, List<String> maps,
        Integer entryFee, Integer prize, Integer slots, Integer filled, Integer available,
        String startDate, String endDate, String time, String status,
        String description, List<String> rules
) {
    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");

    public static TournamentResponse from(Tournament t) {
        return new TournamentResponse(String.valueOf(t.getId()), t.getTitle(), t.getOrganizer(), t.getGame(),
                t.getFormat(), t.getMode(), t.getPerspective(), t.getMainMap(), t.getMapList(),
                t.getEntryFee(), t.getPrize(), t.getSlots(), t.getFilled(),
                Math.max(0, t.getSlots() - t.getFilled()),
                t.getStartDate().toString(), t.getEndDate().toString(), t.getTime().format(HHMM),
                t.getStatus().getLabel(), t.getDescription(), t.getRuleList());
    }
}
