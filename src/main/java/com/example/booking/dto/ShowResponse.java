package com.example.booking.dto;

import java.time.LocalDateTime;

public record ShowResponse(
        Long id,
        Long movieId,
        String movieTitle,
        Long screenId,
        String screenName,
        Long theaterId,
        String theaterName,   // ADD THIS
        LocalDateTime startTime,
        LocalDateTime endTime,
        Double basePrice,
        boolean active
) {}
