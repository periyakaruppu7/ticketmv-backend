package com.example.booking.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.booking.entity.Screen;
import com.example.booking.service.ScreenService;

@RestController
@RequestMapping("/admin/screens")
public class AdminScreenController {

    private final ScreenService service;

    public AdminScreenController(ScreenService service) {
        this.service = service;
    }

    @PostMapping
    public Screen create(@RequestBody Screen s) {
        return service.create(s);
    }

    @PutMapping("/{id}")
    public Screen update(@PathVariable Long id, @RequestBody Screen s) {
        return service.update(id, s);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public List<Screen> list() {
        return service.all();
    }

    @GetMapping("/{id}")
    public Screen get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/theater/{theaterId}")
    public List<Screen> byTheater(@PathVariable Long theaterId) {
        return service.byTheater(theaterId);
    }
}
