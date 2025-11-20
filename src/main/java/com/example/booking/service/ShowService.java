package com.example.booking.service;

import com.example.booking.entity.Movie;
import com.example.booking.entity.Screen;
import com.example.booking.entity.ShowTime;
import com.example.booking.repository.MovieRepository;
import com.example.booking.repository.ScreenRepository;
import com.example.booking.repository.ShowTimeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShowService {

    private final ShowTimeRepository repo;
    private final MovieRepository movieRepo;
    private final ScreenRepository screenRepo;

    public ShowService(ShowTimeRepository repo,
                       MovieRepository movieRepo,
                       ScreenRepository screenRepo) {
        this.repo = repo;
        this.movieRepo = movieRepo;
        this.screenRepo = screenRepo;
    }

    // -----------------------------
    // USER FUNCTIONS
    // -----------------------------
    public List<ShowTime> findByMovieAndWindow(Long movieId, LocalDateTime from, LocalDateTime to) {
        return repo.findByMovieIdAndStartTimeBetween(movieId, from, to);
    }

    public ShowTime get(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Showtime not found"));
    }

    // -----------------------------
    // ADMIN FUNCTIONS
    // -----------------------------
    public ShowTime create(ShowTime s) {

        // Load FULL MOVIE entity (not only ID)
        Movie movie = movieRepo.findById(s.getMovie().getId())
                .orElseThrow(() -> new RuntimeException("Movie not found"));

        // Load FULL SCREEN entity (with THEATER)
        Screen screen = screenRepo.findById(s.getScreen().getId())
                .orElseThrow(() -> new RuntimeException("Screen not found"));

        s.setMovie(movie);
        s.setScreen(screen);

        validateShow(s);

        return repo.save(s);
    }

    public ShowTime update(Long id, ShowTime updated) {
        ShowTime s = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Showtime not found"));

        Movie movie = movieRepo.findById(updated.getMovie().getId())
                .orElseThrow(() -> new RuntimeException("Movie not found"));

        Screen screen = screenRepo.findById(updated.getScreen().getId())
                .orElseThrow(() -> new RuntimeException("Screen not found"));

        s.setMovie(movie);
        s.setScreen(screen);
        s.setStartTime(updated.getStartTime());
        s.setEndTime(updated.getEndTime());
        s.setBasePrice(updated.getBasePrice());
        s.setActive(updated.isActive());

        validateShow(s);
        return repo.save(s);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Showtime not found");
        }
        repo.deleteById(id);
    }

    public List<ShowTime> listAll() {
        return repo.findAll();
    }

    public List<ShowTime> listByMovie(Long movieId) {
    LocalDateTime now = LocalDateTime.now();
    return repo.findByMovieId(movieId)
            .stream()
            .filter(s -> s.getStartTime().isAfter(now))
            .toList();
}


    public List<ShowTime> listByScreen(Long screenId) {
        return repo.findByScreenId(screenId);
    }

    public ShowTime findById(Long id) {
        return repo.findById(id).orElseThrow();
    }

    // -----------------------------
    // ADMIN VALIDATION
    // -----------------------------
    private void validateShow(ShowTime s) {
        if (s.getMovie() == null || s.getMovie().getId() == null)
            throw new RuntimeException("Movie is required");

        if (s.getScreen() == null || s.getScreen().getId() == null)
            throw new RuntimeException("Screen is required");

        if (s.getStartTime() == null || s.getEndTime() == null)
            throw new RuntimeException("Start and end time required");

        if (s.getEndTime().isBefore(s.getStartTime()))
            throw new RuntimeException("End time cannot be before start");
    }
}
