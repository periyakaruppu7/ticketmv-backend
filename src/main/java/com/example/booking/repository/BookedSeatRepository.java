package com.example.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.booking.entity.BookedSeat;

import java.util.List;

public interface BookedSeatRepository extends JpaRepository<BookedSeat, Long> {
    List<BookedSeat> findByShowTimeId(Long showTimeId);

    boolean existsByShowTimeIdAndSeatId(Long showTimeId, Long seatId);

    @Query("""
    SELECT bs.seat.seatCode 
    FROM BookedSeat bs 
    WHERE bs.showTime.id = :showId 
    AND bs.seat.seatCode IN :seatCodes
""")
List<String> findBookedSeatCodes(Long showId, List<String> seatCodes);

@Query("""
        SELECT bs.seat.seatCode 
        FROM BookedSeat bs 
        WHERE bs.showTime.id = :showId
    """)
    List<String> findAllBookedSeatCodes(Long showId);

}
