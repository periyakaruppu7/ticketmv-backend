package com.example.booking.service;

import com.example.booking.entity.Movie;
import com.example.booking.repository.MovieRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {

    private final MovieRepository repo;

    public MovieService(MovieRepository repo) {
        this.repo = repo;
    }

    // -----------------------------
    // USER / PUBLIC FUNCTIONS
    // -----------------------------

    public Page<Movie> listActive(int page, int size) {
        return repo.findByActiveTrue(PageRequest.of(page, size));
    }

    public Movie get(Long id) {
        return repo.findById(id).orElse(null);
    }


    // -----------------------------
    // ADMIN FUNCTIONS
    // -----------------------------

    public Movie save(Movie m) {
        // For new movies default to active=true if not set
        // Active is primitive boolean -> always false initially
        // So if it's false and you want default true:
        if (!m.isActive()) {
            m.setActive(true);
        }
        return repo.save(m);
    }

    public Movie update(Long id, Movie m) {
        Movie existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie not found"));

        existing.setTitle(m.getTitle());
        existing.setDescription(m.getDescription());
        existing.setDurationMinutes(m.getDurationMinutes());
        existing.setRating(m.getRating());
        existing.setGenre(m.getGenre());
        existing.setLanguage(m.getLanguage());
        existing.setPosterUrl(m.getPosterUrl());

        // Use isActive(), NOT getActive()
        existing.setActive(m.isActive());

        return repo.save(existing);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Movie not found");
        }
        repo.deleteById(id);
    }

    public List<Movie> listAll() {
        return repo.findAll();
    }
    
    public List<Movie> searchByTitle(String title) {
    return repo.findByTitleContainingIgnoreCase(title);
}

    

    
}
