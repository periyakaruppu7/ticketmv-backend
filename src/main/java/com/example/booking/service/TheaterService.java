package com.example.booking.service;

import com.example.booking.entity.Theater;
import com.example.booking.repository.TheaterRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TheaterService {

    private final TheaterRepository repo;

    public TheaterService(TheaterRepository repo) {
        this.repo = repo;
    }

    // -----------------------------
    // USER FUNCTIONS
    // -----------------------------
    public List<Theater> all() {
        return repo.findAll();
    }

    public Theater get(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Theater not found"));
    }


    // -----------------------------
    // ADMIN FUNCTIONS
    // -----------------------------
    public Theater create(Theater t) {
        validate(t);
        return repo.save(t);
    }

    public Theater update(Long id, Theater t) {
        Theater existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Theater not found"));

        existing.setName(t.getName());
        existing.setCity(t.getCity());
        existing.setArea(t.getArea());
        existing.setAddress(t.getAddress());

        validate(existing);
        return repo.save(existing);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Theater not found");
        }
        repo.deleteById(id);
    }


    // -----------------------------
    // VALIDATION
    // -----------------------------
    private void validate(Theater t) {
        if (t.getName() == null || t.getName().isBlank())
            throw new RuntimeException("Theater name is required");

        if (t.getCity() == null || t.getCity().isBlank())
            throw new RuntimeException("City is required");

        if (t.getAddress() == null || t.getAddress().isBlank())
            throw new RuntimeException("Address is required");
    }
}
