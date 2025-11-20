package com.example.booking.controller;

import org.springframework.web.bind.annotation.*;

import com.example.booking.entity.Theater;
import com.example.booking.service.TheaterService;

import java.util.List;

@RestController
@RequestMapping("/theaters")
public class TheaterController {
    private final TheaterService svc;

    public TheaterController(TheaterService svc) {
        this.svc = svc;
    }

    @GetMapping
    public List<Theater> all() {
        return svc.all();
    }
}
