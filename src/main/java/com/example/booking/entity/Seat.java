package com.example.booking.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
@Table(name = "seats", uniqueConstraints = @UniqueConstraint(columnNames = { "screen_id", "row_no", "col_no" }))
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) // better than EAGER
    @JoinColumn(name = "screen_id")
    @JsonIgnore
    private Screen screen;

    private String seatCode;

    private Integer rowNo;

    private Integer colNo;

    @Enumerated(EnumType.STRING)
    private SeatType seatType;

    private Integer price;
}
