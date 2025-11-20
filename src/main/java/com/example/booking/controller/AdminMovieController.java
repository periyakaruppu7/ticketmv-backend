package com.example.booking.controller;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.booking.entity.Movie;
import com.example.booking.service.MovieService;

import java.util.List;


@RestController
@RequestMapping("/admin/movies")
public class AdminMovieController {

    private final MovieService svc;

    public AdminMovieController(MovieService svc) {
        this.svc = svc;
    }

    @PostMapping
    public Movie create(@RequestBody Movie m) {
        return svc.save(m);
    }

    @PutMapping("/{id}")
    public Movie update(@PathVariable Long id, @RequestBody Movie m) {
        return svc.update(id, m);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        svc.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public List<Movie> all() {
        return svc.listAll();
    }
}

