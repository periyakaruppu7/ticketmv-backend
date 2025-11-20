package com.example.booking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.booking.entity.Screen;

public interface ScreenRepository extends JpaRepository<Screen, Long> {
    List<Screen> findByTheaterId(Long theaterId);
}
