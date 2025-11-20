package com.example.booking.dto;

public record SeatResponse(
    Long id,
    String seatCode,
    int rowNo,
    int colNo,
    String seatType,
    int price
) {}

