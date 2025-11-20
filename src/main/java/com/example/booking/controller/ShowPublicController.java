package com.example.booking.controller;

import org.springframework.web.bind.annotation.*;
import com.example.booking.dto.ShowResponse;
import com.example.booking.service.ShowService;
import com.example.booking.entity.ShowTime;

import java.util.List;

@RestController
@RequestMapping("/shows")
public class ShowPublicController {

    private final ShowService svc;

    public ShowPublicController(ShowService svc) {
        this.svc = svc;
    }

    // ---------------------------
    // GET ALL SHOWS FOR A MOVIE
    // ---------------------------
    @GetMapping("/movie/{movieId}")
    public List<ShowResponse> getShowsByMovie(@PathVariable Long movieId) {

        return svc.listByMovie(movieId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ---------------------------
    // GET SINGLE SHOW
    // ---------------------------
    @GetMapping("/{showId}")
    public ShowResponse getShowById(@PathVariable Long showId) {
        ShowTime s = svc.findById(showId);
        return mapToResponse(s);
    }

    // ---------------------------
    // MAPPING FUNCTION
    // ---------------------------
    private ShowResponse mapToResponse(ShowTime s) {

        return new ShowResponse(
                s.getId(),
                s.getMovie().getId(),
                s.getMovie().getTitle(),
                s.getScreen().getId(),
                s.getScreen().getName(),
                s.getScreen().getTheater().getId(),     // Theater ID
                s.getScreen().getTheater().getName(),   // Theater Name
                s.getStartTime(),
                s.getEndTime(),
                s.getBasePrice(),
                s.isActive()
        );
    }
}
