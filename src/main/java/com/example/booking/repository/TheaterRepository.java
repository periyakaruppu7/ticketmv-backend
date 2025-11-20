package com.example.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.booking.entity.Theater;

public interface TheaterRepository extends JpaRepository<Theater, Long> {
}
