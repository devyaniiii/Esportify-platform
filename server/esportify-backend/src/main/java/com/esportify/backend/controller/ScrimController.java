package com.esportify.backend.controller;

import com.esportify.backend.dto.*;
import com.esportify.backend.service.ScrimService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/scrims")
public class ScrimController {

    private final ScrimService service;

    public ScrimController(ScrimService service) {
        this.service = service;
    }

    /** GET /api/scrims?search=&mode=Squad&map=Erangel&maxFee=50&sort=date  (all params optional; "All" is ignored) */
    @GetMapping
    public List<ScrimResponse> list(@RequestParam(required = false) String search,
                                    @RequestParam(required = false) String mode,
                                    @RequestParam(required = false) String map,
                                    @RequestParam(required = false) String maxFee,
                                    @RequestParam(required = false, defaultValue = "date") String sort) {
        return service.search(search, mode, map, maxFee, sort);
    }

    @GetMapping("/{id}")
    public ScrimResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<ScrimResponse> create(@Valid @RequestBody ScrimRequest req) {
        ScrimResponse created = service.create(req);
        return ResponseEntity.created(URI.create("/api/scrims/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public ScrimResponse update(@PathVariable Long id, @Valid @RequestBody ScrimRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // ----- slots -----

    @PatchMapping("/{id}/slots")
    public ScrimResponse updateSlots(@PathVariable Long id, @Valid @RequestBody SlotUpdateRequest req) {
        return service.updateSlots(id, req);
    }

    @PostMapping("/{id}/slots/reserve")
    public ScrimResponse reserve(@PathVariable Long id) {
        return service.reserveSlot(id);
    }

    @PostMapping("/{id}/slots/release")
    public ScrimResponse release(@PathVariable Long id) {
        return service.releaseSlot(id);
    }
}
