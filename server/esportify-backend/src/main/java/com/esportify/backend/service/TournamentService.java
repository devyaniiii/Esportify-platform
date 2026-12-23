package com.esportify.backend.service;

import com.esportify.backend.dto.*;
import com.esportify.backend.entity.Tournament;
import com.esportify.backend.enums.TournamentStatus;
import com.esportify.backend.exception.EventBadRequestException;
import com.esportify.backend.exception.EventNotFoundException;
import com.esportify.backend.repository.TournamentRepository;
import com.esportify.backend.specification.TournamentSpecs;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class TournamentService {

    private final TournamentRepository repo;

    public TournamentService(TournamentRepository repo) {
        this.repo = repo;
    }

    // ---------- CRUD ----------

    @Transactional
    public TournamentResponse create(TournamentRequest req) {
        validateDates(req);
        Tournament t = new Tournament();
        apply(t, req);
        t.setFilled(0);
        t.setStatus(statusAt(t));
        return TournamentResponse.from(repo.save(t));
    }

    /** sort: date (default) | prize | fee  — same keys as the frontend. */
    @Transactional(readOnly = true)
    public List<TournamentResponse> search(String search, String format, String status,
                                           Boolean onlyOpen, String sort) {
        TournamentStatus st = TournamentStatus.parse(status);
        return repo.findAll(TournamentSpecs.filter(search, format, st, onlyOpen)).stream()
                .sorted(comparator(sort))
                .map(TournamentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TournamentResponse get(Long id) {
        return TournamentResponse.from(find(id));
    }

    @Transactional
    public TournamentResponse update(Long id, TournamentRequest req) {
        validateDates(req);
        Tournament t = lock(id);
        advance(t);
        if (t.getStatus() == TournamentStatus.COMPLETED) {
            throw new EventBadRequestException("Completed tournaments cannot be edited");
        }
        if (req.slots() < t.getFilled()) {
            throw new EventBadRequestException("slots (" + req.slots() + ") cannot be less than already filled slots (" + t.getFilled() + ")");
        }
        apply(t, req);
        advance(t);
        return TournamentResponse.from(repo.save(t));
    }

    @Transactional
    public void delete(Long id) {
        Tournament t = lock(id);
        if (t.getFilled() > 0) throw new EventBadRequestException("Cannot delete an event with booked slots");
        repo.delete(t);
    }

    // ---------- slots ----------

    /** Organizer changes the total number of slots. */
    @Transactional
    public TournamentResponse updateSlots(Long id, SlotUpdateRequest req) {
        Tournament t = lock(id);
        advance(t);
        if (t.getStatus() == TournamentStatus.COMPLETED) {
            throw new EventBadRequestException("Cannot change slots of a completed tournament");
        }
        if (req.slots() < t.getFilled()) {
            throw new EventBadRequestException("slots cannot be less than filled slots (" + t.getFilled() + ")");
        }
        t.setSlots(req.slots());
        return TournamentResponse.from(repo.save(t));
    }

    /** Called when a booking is confirmed. Atomic: two teams can never take the last slot. */
    @Transactional
    public TournamentResponse reserveSlot(Long id) {
        Tournament t = lock(id);
        advance(t);
        if (t.getStatus() != TournamentStatus.UPCOMING) {
            throw new EventBadRequestException("Registration is closed: tournament is " + t.getStatus().getLabel());
        }
        if (t.getFilled() >= t.getSlots()) throw new EventBadRequestException("Slots full");
        t.setFilled(t.getFilled() + 1);
        return TournamentResponse.from(t);
    }

    /** Called when a booking is cancelled. */
    @Transactional
    public TournamentResponse releaseSlot(Long id) {
        Tournament t = lock(id);
        advance(t);
        if (t.getFilled() == 0 || t.getStatus() != TournamentStatus.UPCOMING) {
            throw new EventBadRequestException("No booked slot to release (or tournament is not Upcoming)");
        }
        t.setFilled(t.getFilled() - 1);
        return TournamentResponse.from(t);
    }

    // ---------- status ----------

    /** Manual change by admin. Only forward: Upcoming -> Live -> Completed. */
    @Transactional
    public TournamentResponse updateStatus(Long id, StatusUpdateRequest req) {
        TournamentStatus to = TournamentStatus.parse(req.status());
        if (to == null) throw new EventBadRequestException("status is required");
        Tournament t = lock(id);
        if (to == t.getStatus()) return TournamentResponse.from(t);
        if (to.ordinal() != t.getStatus().ordinal() + 1) {
            throw new EventBadRequestException("Invalid status change: " + t.getStatus().getLabel() + " -> " + to.getLabel());
        }
        t.setStatus(to);
        return TournamentResponse.from(repo.save(t));
    }

    /** Run by the scheduler: moves tournaments through their lifecycle from their start/end date + start time. */
    @Transactional
    public void syncStatusesWithDates() {
        for (Long id : repo.findIdsByStatusNot(TournamentStatus.COMPLETED)) {
            repo.findForUpdate(id).ifPresent(this::advance);
        }
    }

    private TournamentStatus statusAt(Tournament t) {
        LocalDateTime now = EventText.now();
        if (!now.isBefore(t.getEndDate().plusDays(1).atStartOfDay())) return TournamentStatus.COMPLETED;
        if (!now.isBefore(t.getStartDate().atTime(t.getTime()))) return TournamentStatus.LIVE;
        return TournamentStatus.UPCOMING;
    }

    private void advance(Tournament t) {
        TournamentStatus next = statusAt(t);
        if (next.ordinal() > t.getStatus().ordinal()) t.setStatus(next);
    }

    // ---------- helpers ----------

    private Tournament lock(Long id) {
        return repo.findForUpdate(id).orElseThrow(() -> new EventNotFoundException("Tournament", id));
    }

    private Tournament find(Long id) {
        return repo.findById(id).orElseThrow(() -> new EventNotFoundException("Tournament", id));
    }

    private Comparator<Tournament> comparator(String sort) {
        Comparator<Tournament> byDate = Comparator.comparing(Tournament::getStartDate).thenComparing(Tournament::getTime);
        if (sort == null) return byDate;
        return switch (sort) {
            case "prize" -> Comparator.comparing(Tournament::getPrize).reversed();
            case "fee" -> Comparator.comparing(Tournament::getEntryFee);
            default -> byDate;
        };
    }

    private void validateDates(TournamentRequest r) {
        if (r.endDate().isBefore(r.startDate())) {
            throw new EventBadRequestException("endDate cannot be before startDate");
        }
    }

    private void apply(Tournament t, TournamentRequest r) {
        t.setTitle(r.title().trim());
        t.setOrganizer(r.organizer().trim());
        t.setGame(r.game() == null || r.game().isBlank() ? "BGMI" : r.game().trim());
        t.setMode(EventText.capitalize(r.mode()));
        t.setPerspective(r.perspective() == null || r.perspective().isBlank() ? "TPP" : r.perspective().toUpperCase(java.util.Locale.ROOT));
        EventText.checkList(r.maps(), 300, "maps", true);
        t.setMapList(r.maps());
        t.setEntryFee(r.entryFee());
        t.setPrize(r.prize());
        t.setSlots(r.slots());
        t.setStartDate(r.startDate());
        t.setEndDate(r.endDate());
        t.setTime(r.time());
        t.setDescription(r.description());
        EventText.checkList(r.rules(), 3000, "rules", false);
        t.setRuleList(r.rules());
    }
}
