package com.example.booking.controller;

import com.example.booking.entity.Theater;
import com.example.booking.service.TheaterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/theaters")
public class AdminTheaterController {

    private final TheaterService svc;

    public AdminTheaterController(TheaterService svc) {
        this.svc = svc;
    }

    @PostMapping
    public Theater create(@RequestBody Theater t) {
        return svc.create(t);
    }

    @PutMapping("/{id}")
    public Theater update(@PathVariable Long id, @RequestBody Theater t) {
        return svc.update(id, t);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        svc.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public List<Theater> list() {
        return svc.all();
    }

    @GetMapping("/{id}")
    public Theater get(@PathVariable Long id) {
        return svc.get(id);
    }
}
