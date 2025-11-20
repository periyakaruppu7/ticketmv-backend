package com.example.booking.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.booking.entity.Screen;
import com.example.booking.entity.Theater;
import com.example.booking.repository.ScreenRepository;
import com.example.booking.repository.TheaterRepository;

@Service
public class ScreenService {

    private final ScreenRepository repo;
    private final TheaterRepository theaterRepo;

    public ScreenService(ScreenRepository repo, TheaterRepository theaterRepo) {
        this.repo = repo;
        this.theaterRepo = theaterRepo;
    }

    public Screen create(Screen s) {
        Theater theater = theaterRepo.findById(s.getTheater().getId())
                .orElseThrow(() -> new RuntimeException("Theater not found"));

        s.setTheater(theater);

        return repo.save(s);
    }

    public Screen update(Long id, Screen s) {
        Screen existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Screen not found"));

        existing.setName(s.getName());
        existing.setRowsCount(s.getRowsCount());
        existing.setColsCount(s.getColsCount());

        if (s.getTheater() != null && s.getTheater().getId() != null) {
            Theater theater = theaterRepo.findById(s.getTheater().getId())
                    .orElseThrow(() -> new RuntimeException("Theater not found"));
            existing.setTheater(theater);
        }

        return repo.save(existing);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    public Screen get(Long id) {
        return repo.findById(id).orElse(null);
    }

    public List<Screen> all() {
        return repo.findAll();
    }

    public List<Screen> byTheater(Long theaterId) {
        return repo.findByTheaterId(theaterId);
    }
}
