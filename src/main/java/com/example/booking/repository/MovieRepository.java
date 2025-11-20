package com.example.booking.repository;

import com.example.booking.entity.Movie;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    Page<Movie> findByActiveTrue(Pageable pageable);

    List<Movie> findByTitleContainingIgnoreCase(String title);



    
}
