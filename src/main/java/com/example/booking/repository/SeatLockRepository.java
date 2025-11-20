package com.example.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.booking.entity.SeatLock;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SeatLockRepository extends JpaRepository<SeatLock, Long> {

    Optional<SeatLock> findByShowTimeIdAndSeatId(Long showId, Long seatId);

    List<SeatLock> findByShowTimeId(Long showId);

    List<SeatLock> findByExpiresAtBefore(LocalDateTime time);

    // *** ADD THIS ***
    List<SeatLock> findByUserIdAndShowTimeId(Long userId, Long showTimeId);
}
