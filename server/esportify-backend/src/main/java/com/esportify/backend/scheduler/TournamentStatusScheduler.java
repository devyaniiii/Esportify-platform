package com.esportify.backend.scheduler;

import com.esportify.backend.service.TournamentService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Automatically moves tournaments UPCOMING -> LIVE -> COMPLETED based on start/end dates. */
@Component
public class TournamentStatusScheduler {

    private final TournamentService service;

    public TournamentStatusScheduler(TournamentService service) {
        this.service = service;
    }

    @Scheduled(fixedRate = 60_000, initialDelay = 10_000)
    public void run() {
        service.syncStatusesWithDates();
    }
}
