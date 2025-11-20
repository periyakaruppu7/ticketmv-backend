package com.example.booking.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Best practice: LAZY for ManyToOne
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    private String transactionId;

    private Double amount;

    private String status;

    // FIX: Builder ignores initializer unless @Builder.Default is used
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
