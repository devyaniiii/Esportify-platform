package com.esportify.backend.controller;

import com.esportify.backend.dto.*;
import com.esportify.backend.service.TournamentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tournaments")
public class TournamentController {

    private final TournamentService service;

    public TournamentController(TournamentService service) {
        this.service = service;
    }

    /** GET /api/tournaments?search=&format=Squad&status=Upcoming&onlyOpen=true&sort=date|prize|fee */
    @GetMapping
    public List<TournamentResponse> list(@RequestParam(required = false) String search,
                                         @RequestParam(required = false) String format,
                                         @RequestParam(required = false) String status,
                                         @RequestParam(required = false) Boolean onlyOpen,
                                         @RequestParam(required = false, defaultValue = "date") String sort) {
        return service.search(search, format, status, onlyOpen, sort);
    }

    @GetMapping("/{id}")
    public TournamentResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<TournamentResponse> create(@Valid @RequestBody TournamentRequest req) {
        TournamentResponse created = service.create(req);
        return ResponseEntity.created(URI.create("/api/tournaments/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public TournamentResponse update(@PathVariable Long id, @Valid @RequestBody TournamentRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // ----- slots -----

    @PatchMapping("/{id}/slots")
    public TournamentResponse updateSlots(@PathVariable Long id, @Valid @RequestBody SlotUpdateRequest req) {
        return service.updateSlots(id, req);
    }

    @PostMapping("/{id}/slots/reserve")
    public TournamentResponse reserve(@PathVariable Long id) {
        return service.reserveSlot(id);
    }

    @PostMapping("/{id}/slots/release")
    public TournamentResponse release(@PathVariable Long id) {
        return service.releaseSlot(id);
    }

    // ----- status -----

    @PatchMapping("/{id}/status")
    public TournamentResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest req) {
        return service.updateStatus(id, req);
    }
}
