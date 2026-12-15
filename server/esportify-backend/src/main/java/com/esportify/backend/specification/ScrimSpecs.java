package com.esportify.backend.specification;

import com.esportify.backend.entity.Scrim;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ScrimSpecs {
    private ScrimSpecs() {}

    /**
     * search  -> title, organizer, maps, mode (like the frontend search box)
     * mode    -> Solo / Duo / Squad   ("All" or empty = ignore)
     * map     -> Erangel / Miramar / Sanhok / Livik
     * maxFee  -> fee <= maxFee  (0 = free only)
     */
    public static Specification<Scrim> filter(String search, String mode, String map, Integer maxFee) {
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
            if (has(mode)) p.add(cb.equal(cb.lower(root.<String>get("mode")), mode.trim().toLowerCase(java.util.Locale.ROOT)));
            if (has(map)) p.add(cb.like(cb.concat(cb.concat("||", cb.lower(root.<String>get("maps"))), "||"),
                    "%||" + escape(map.trim().toLowerCase(java.util.Locale.ROOT)) + "||%", '!'));
            if (maxFee != null) p.add(cb.lessThanOrEqualTo(root.<Integer>get("fee"), maxFee));
            return cb.and(p.toArray(new Predicate[0]));
        };
    }

    private static String escape(String text) { return text.replace("!", "!!").replace("%", "!%").replace("_", "!_"); }

    private static boolean has(String s) {
        return s != null && !s.isBlank() && !s.equalsIgnoreCase("all");
    }
}
