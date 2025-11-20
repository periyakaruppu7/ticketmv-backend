package com.example.booking.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.booking.dto.ShowResponse;
import com.example.booking.entity.ShowTime;
import com.example.booking.service.ShowService;


@RestController
@RequestMapping("/admin/shows")
public class AdminShowController {

    private final ShowService svc;

    public AdminShowController(ShowService svc) {
        this.svc = svc;
    }

    // ---------------------------
    // CREATE SHOW
    // ---------------------------
    @PostMapping
    public ShowResponse create(@RequestBody ShowTime s) {
        ShowTime saved = svc.create(s);
        return map(saved);
    }

    // ---------------------------
    // UPDATE SHOW
    // ---------------------------
    @PutMapping("/{id}")
    public ShowResponse update(@PathVariable Long id, @RequestBody ShowTime s) {
        ShowTime updated = svc.update(id, s);
        return map(updated);
    }

    // ---------------------------
    // DELETE SHOW
    // ---------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        svc.delete(id);
        return ResponseEntity.ok("Deleted");
    }

    // ---------------------------
    // LIST ALL SHOWS
    // ---------------------------
    @GetMapping
    public List<ShowResponse> list() {
        return svc.listAll()
                .stream()
                .map(this::map)
                .toList();
    }

    // ---------------------------
    // MAPPING METHOD
    // ---------------------------
    private ShowResponse map(ShowTime s) {
        return new ShowResponse(
                s.getId(),
                s.getMovie().getId(),
                s.getMovie().getTitle(),
                s.getScreen().getId(),
                s.getScreen().getName(),
                s.getScreen().getTheater().getId(),     // THEATER ID
                s.getScreen().getTheater().getName(),   // THEATER NAME
                s.getStartTime(),
                s.getEndTime(),
                s.getBasePrice(),
                s.isActive()
        );
    }
}
