package com.esportify.backend.specification;

import com.esportify.backend.entity.Tournament;
import com.esportify.backend.enums.TournamentStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class TournamentSpecs {
    private TournamentSpecs() {}

    /**
     * search -> title, organizer, maps, mode (frontend search box)
     * format -> Solo / Duo / Squad ("All" or empty = ignore)
     * status -> Upcoming / Live / Completed (optional)
     * onlyOpen -> true = only tournaments that still have free slots
     */
    public static Specification<Tournament> filter(String search, String format, TournamentStatus status,
                                                   Boolean onlyOpen) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (has(search)) {
                String like = "%" + escape(search.trim().toLowerCase(java.util.Locale.ROOT)) + "%";
                p.add(cb.or(
                        cb.like(cb.lower(root.<String>get("title")), like, '!'),
                        cb.like(cb.lower(root.<String>get("organizer")), like, '!'),
                        cb.like(cb.lower(root.<String>get("maps")), like, '!'),
                        cb.like(cb.lower(root.<String>get("mode")), like, '!')));
            }
            if (has(format)) p.add(cb.equal(cb.lower(root.<String>get("mode")), format.trim().toLowerCase(java.util.Locale.ROOT)));
            if (status != null) p.add(cb.equal(root.get("status"), status));
            if (Boolean.TRUE.equals(onlyOpen))
                p.add(cb.and(cb.lessThan(root.<Integer>get("filled"), root.<Integer>get("slots")),
                        cb.equal(root.get("status"), TournamentStatus.UPCOMING)));
            return cb.and(p.toArray(new Predicate[0]));
        };
    }

    private static String escape(String text) { return text.replace("!", "!!").replace("%", "!%").replace("_", "!_"); }

    private static boolean has(String s) {
        return s != null && !s.isBlank() && !s.equalsIgnoreCase("all");
    }
}
