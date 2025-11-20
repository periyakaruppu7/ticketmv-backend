package com.example.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.booking.entity.ShowTime;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowTimeRepository extends JpaRepository<ShowTime, Long> {
    List<ShowTime> findByMovieIdAndStartTimeBetween(Long movieId, LocalDateTime start, LocalDateTime end);
    List<ShowTime> findByMovieId(Long movieId);
    List<ShowTime> findByScreenId(Long screenId);

    List<ShowTime> findByMovieIdAndStartTimeAfter(Long movieId, LocalDateTime now);

}

