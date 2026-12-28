package com.esportify.backend.config;

import com.esportify.backend.entity.Scrim;
import com.esportify.backend.entity.Tournament;
import com.esportify.backend.repository.ScrimRepository;
import com.esportify.backend.repository.TournamentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Loads the same sample events as the frontend's src/data/events.js, ONLY when the tables are empty.
 * Dates are relative to today so the sample tournaments stay "Upcoming".
 * Turn off with  app.seed.enabled=false
 */
@Configuration
public class SampleDataSeeder {

    @Bean
    CommandLineRunner seedEvents(ScrimRepository scrims, TournamentRepository tournaments,
                                 @Value("${app.seed.enabled:false}") boolean enabled) {
        return args -> {
            if (!enabled) return;
            LocalDate today = LocalDate.now(java.time.ZoneId.of("Asia/Kolkata"));

            if (scrims.count() == 0) {
                scrims.saveAll(List.of(
                    scrim("Midnight Squad Scrim", "Esportify Arena", "Erangel", "Squad", "TPP", 50, 1000, 25, 18, today.plusDays(2), "18:00"),
                    scrim("Miramar Duo Clash", "DropZone Gaming", "Miramar", "Duo", "TPP", 30, 500, 25, 12, today.plusDays(3), "19:00"),
                    scrim("Solo Survival Series", "Esportify Arena", "Sanhok", "Solo", "FPP", 20, 300, 50, 32, today.plusDays(4), "17:00"),
                    scrim("Pro League Qualifier", "NextLevel Esports", "Erangel", "Squad", "TPP", 100, 2500, 25, 20, today.plusDays(5), "20:00"),
                    scrim("Desert Duo Cup", "DropZone Gaming", "Miramar", "Duo", "TPP", 40, 800, 25, 10, today.plusDays(6), "18:30"),
                    scrim("Livik Quick Rush", "NextLevel Esports", "Livik", "Solo", "TPP", 10, 200, 50, 15, today.plusDays(7), "19:30")));
            }

            if (tournaments.count() == 0) {
                tournaments.saveAll(List.of(
                    tournament("Esportify Championship Series", "Esportify Arena", "Squad", "TPP", List.of("Erangel", "Miramar"), 199, 25000, 64, 42,
                        today.plusDays(10), today.plusDays(12), "18:00",
                        "A multi-round community championship for coordinated squads. Qualify through the group stage and fight your way into the finals.",
                        List.of("Use your registered in-game IDs.", "Join the lobby before the scheduled start.", "No cheating, exploits, or abusive conduct.", "Organizer decisions on disputes are final.")),
                    tournament("GreenZone Weekend Cup", "DropZone Gaming", "Squad", "TPP", List.of("Erangel"), 99, 10000, 32, 21,
                        today.plusDays(14), today.plusDays(14), "19:00",
                        "A fast-paced weekend cup for squads to test rotations, team fights, and end-game decisions.",
                        List.of("Register a complete squad.", "Follow room-host instructions.", "Do not share private lobby details.", "Keep communication respectful.")),
                    tournament("Solo Ace Invitational", "NextLevel Esports", "Solo", "FPP", List.of("Sanhok", "Livik"), 49, 5000, 100, 67,
                        today.plusDays(20), today.plusDays(20), "17:30",
                        "A solo invitational rewarding smart positioning, controlled aggression, and consistent survival.",
                        List.of("One registration per player.", "Use your registered in-game name.", "Late arrivals may lose their slot.", "Respect tournament staff and players.")),
                    tournament("Rookie Rising Tournament", "Esportify Arena", "Duo", "TPP", List.of("Miramar"), 0, 3000, 48, 30,
                        today.plusDays(24), today.plusDays(24), "18:30",
                        "A beginner-friendly duo event to learn tournament pacing and compete in a welcoming lobby.",
                        List.of("Both duo members must register.", "Follow the match schedule.", "Keep communication respectful.", "Report issues to the organizer."))));
            }
        };
    }

    private static Scrim scrim(String title, String organizer, String map, String mode, String perspective,
                               int fee, int prize, int slots, int filled, LocalDate date, String time) {
        Scrim s = new Scrim();
        s.setTitle(title);
        s.setOrganizer(organizer);
        s.setMapList(List.of(map));
        s.setMode(mode);
        s.setPerspective(perspective);
        s.setFee(fee);
        s.setPrize(prize);
        s.setSlots(slots);
        s.setFilled(0);
        s.setDate(date);
        s.setTime(LocalTime.parse(time));
        return s;
    }

    private static Tournament tournament(String title, String organizer, String mode, String perspective,
                                         List<String> maps, int entryFee, int prize, int slots, int filled,
                                         LocalDate start, LocalDate end, String time, String description,
                                         List<String> rules) {
        Tournament t = new Tournament();
        t.setTitle(title);
        t.setOrganizer(organizer);
        t.setGame("BGMI");
        t.setMode(mode);
        t.setPerspective(perspective);
        t.setMapList(maps);
        t.setEntryFee(entryFee);
        t.setPrize(prize);
        t.setSlots(slots);
        t.setFilled(0);
        t.setStartDate(start);
        t.setEndDate(end);
        t.setTime(LocalTime.parse(time));
        t.setDescription(description);
        t.setRuleList(rules);
        return t;
    }
}
