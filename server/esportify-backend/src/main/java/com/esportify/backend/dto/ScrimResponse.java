package com.esportify.backend.dto;

import com.esportify.backend.entity.Scrim;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Same shape as the objects in the frontend's src/data/events.js (scrims). */
public record ScrimResponse(
        String id, String title, String organizer, String map, List<String> maps,
        String mode, String perspective, Integer fee, Integer prize,
        Integer slots, Integer filled, Integer available, String date, String time
) {
    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");

    public static ScrimResponse from(Scrim s) {
        return new ScrimResponse(String.valueOf(s.getId()), s.getTitle(), s.getOrganizer(), s.getMainMap(),
                s.getMapList(), s.getMode(), s.getPerspective(), s.getFee(), s.getPrize(),
                s.getSlots(), s.getFilled(), Math.max(0, s.getSlots() - s.getFilled()),
                s.getDate().toString(), s.getTime().format(HHMM));
    }
}
