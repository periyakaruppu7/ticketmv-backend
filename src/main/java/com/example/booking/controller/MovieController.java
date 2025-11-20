package com.example.booking.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import com.example.booking.entity.Movie;
import com.example.booking.service.MovieService;

@RestController
@RequestMapping("/movies")
public class MovieController {
    private final MovieService svc;

    public MovieController(MovieService svc) {
        this.svc = svc;
    }

    @GetMapping
    public Page<Movie> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return svc.listActive(page, size);
    }

    @GetMapping("/{id}")
    public Movie get(@PathVariable Long id) {
        return svc.get(id);
    }

    @GetMapping("/search")
    public List<Movie> searchMovies(@RequestParam String title) {
        return svc.searchByTitle(title);
    }

}
