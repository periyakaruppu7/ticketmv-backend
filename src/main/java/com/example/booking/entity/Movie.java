package com.example.booking.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "movies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 2000)
    private String description;

    private String genre;

    private Integer durationMinutes;

    private String language;

    private Double rating;

    private String posterUrl;

    @Builder.Default
    private boolean active = true;

    // OPTIONAL but recommended for stability
    // Prevents infinite recursion if bi-direction gets added later
    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private java.util.List<ShowTime> showTimes = new java.util.ArrayList<>();
}
