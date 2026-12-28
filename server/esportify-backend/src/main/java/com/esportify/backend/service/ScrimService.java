package com.esportify.backend.service;

import com.esportify.backend.dto.*;
import com.esportify.backend.entity.Scrim;
import com.esportify.backend.exception.EventBadRequestException;
import com.esportify.backend.exception.EventNotFoundException;
import com.esportify.backend.repository.ScrimRepository;
import com.esportify.backend.specification.ScrimSpecs;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class ScrimService {

    private final ScrimRepository repo;

    public ScrimService(ScrimRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public ScrimResponse create(ScrimRequest req) {
        Scrim s = new Scrim();
        apply(s, req);
        s.setFilled(0);
        return ScrimResponse.from(repo.save(s));
    }

    /** sort: date (default) | feeLow | feeHigh | slots (most open slots) | prize  — same keys as the frontend. */
    @Transactional(readOnly = true)
    public List<ScrimResponse> search(String search, String mode, String map, String maxFee, String sort) {
        Integer fee = parseFee(maxFee);
        return repo.findAll(ScrimSpecs.filter(search, mode, map, fee)).stream()
                .sorted(comparator(sort))
                .map(ScrimResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ScrimResponse get(Long id) {
        return ScrimResponse.from(find(id));
    }

    @Transactional
    public ScrimResponse update(Long id, ScrimRequest req) {
        Scrim s = lock(id);
        if (req.slots() < s.getFilled()) {
            throw new EventBadRequestException("slots (" + req.slots() + ") cannot be less than already booked slots (" + s.getFilled() + ")");
        }
        apply(s, req);
        return ScrimResponse.from(repo.save(s));
    }

    @Transactional
    public void delete(Long id) {
        Scrim s = lock(id);
        if (s.getFilled() > 0) throw new EventBadRequestException("Cannot delete an event with booked slots");
        repo.delete(s);
    }

    // ---------- slots ----------

    @Transactional
    public ScrimResponse updateSlots(Long id, SlotUpdateRequest req) {
        Scrim s = lock(id);
        if (req.slots() < s.getFilled()) {
            throw new EventBadRequestException("slots cannot be less than booked slots (" + s.getFilled() + ")");
        }
        s.setSlots(req.slots());
        return ScrimResponse.from(repo.save(s));
    }

    /** Called when a booking is confirmed. Atomic: two players can never take the last slot. */
    @Transactional
    public ScrimResponse reserveSlot(Long id) {
        Scrim s = lock(id);
        if (s.getFilled() >= s.getSlots()) throw new EventBadRequestException("Slots full");
        if (!EventText.now().isBefore(s.getDate().atTime(s.getTime()))) throw new EventBadRequestException("Scrim has already started");
        s.setFilled(s.getFilled() + 1);
        return ScrimResponse.from(s);
    }

    /** Called when a booking is cancelled. */
    @Transactional
    public ScrimResponse releaseSlot(Long id) {
        Scrim s = lock(id);
        if (s.getFilled() == 0) throw new EventBadRequestException("No booked slot to release");
        s.setFilled(s.getFilled() - 1);
        return ScrimResponse.from(s);
    }

    // ---------- helpers ----------

    private Scrim lock(Long id) {
        return repo.findForUpdate(id).orElseThrow(() -> new EventNotFoundException("Scrim", id));
    }

    private Scrim find(Long id) {
        return repo.findById(id).orElseThrow(() -> new EventNotFoundException("Scrim", id));
    }

    private Integer parseFee(String maxFee) {
        if (maxFee == null || maxFee.isBlank() || maxFee.equalsIgnoreCase("all")) return null;
        try {
            int fee = Integer.parseInt(maxFee.trim());
            if (fee < 0) throw new EventBadRequestException("maxFee cannot be negative");
            return fee;
        } catch (NumberFormatException e) {
            throw new EventBadRequestException("maxFee must be a number or 'All'");
        }
    }

    private Comparator<Scrim> comparator(String sort) {
        Comparator<Scrim> byDate = Comparator.comparing(Scrim::getDate).thenComparing(Scrim::getTime);
        if (sort == null) return byDate;
        return switch (sort) {
            case "feeLow" -> Comparator.comparing(Scrim::getFee);
            case "feeHigh" -> Comparator.comparing(Scrim::getFee).reversed();
            case "prize" -> Comparator.comparing(Scrim::getPrize).reversed();
            case "slots" -> Comparator.comparing((Scrim s) -> s.getSlots() - s.getFilled()).reversed();
            default -> byDate;
        };
    }

    private void apply(Scrim s, ScrimRequest r) {
        s.setTitle(r.title().trim());
        s.setOrganizer(r.organizer().trim());
        EventText.checkList(r.maps(), 300, "maps", true);
        s.setMapList(r.maps());
        s.setMode(EventText.capitalize(r.mode()));
        s.setPerspective(r.perspective() == null || r.perspective().isBlank() ? "TPP" : r.perspective().toUpperCase(java.util.Locale.ROOT));
        s.setFee(r.fee());
        s.setPrize(r.prize());
        s.setSlots(r.slots());
        s.setDate(r.date());
        s.setTime(r.time());
    }
}
