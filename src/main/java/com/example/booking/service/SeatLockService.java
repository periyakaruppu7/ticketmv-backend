package com.example.booking.service;

import com.example.booking.entity.Seat;
import com.example.booking.entity.SeatLock;
import com.example.booking.entity.ShowTime;
import com.example.booking.entity.User;
import com.example.booking.repository.SeatLockRepository;
import com.example.booking.repository.BookedSeatRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SeatLockService {

    private final SeatLockRepository lockRepo;
    private final BookedSeatRepository bookedRepo;

    public SeatLockService(SeatLockRepository lockRepo, BookedSeatRepository bookedRepo) {
        this.lockRepo = lockRepo;
        this.bookedRepo = bookedRepo;
    }

    // ----------------------------------------------------------
    // LIST LOCKS FOR A SHOW (ONLY ACTIVE)
    // ----------------------------------------------------------
    public List<SeatLock> listLocksForShow(Long showId) {
        cleanupExpiredLocks();  // auto remove expired
        return lockRepo.findByShowTimeId(showId);
    }

    // ----------------------------------------------------------
    // LOCK SEAT FOR USER
    // ----------------------------------------------------------
    public SeatLock lockSeat(User user, ShowTime show, Seat seat, int seconds) {

        // 1. Already booked?
        if (bookedRepo.existsByShowTimeIdAndSeatId(show.getId(), seat.getId())) {
            throw new RuntimeException("Seat already booked");
        }

        // 2. Existing lock?
        var existing = lockRepo.findByShowTimeIdAndSeatId(show.getId(), seat.getId());

        if (existing.isPresent()) {
            SeatLock lock = existing.get();

            // if lock belongs to someone else → reject
            if (!lock.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("Seat already locked/booked by another user.");
            }

            // if the same user → extend time
            lock.setExpiresAt(LocalDateTime.now().plusSeconds(seconds));
            return lockRepo.save(lock);
        }

        // 3. Create new lock
        SeatLock newLock = SeatLock.builder()
                .user(user)
                .seat(seat)
                .showTime(show)
                .lockedAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusSeconds(seconds))
                .build();

        return lockRepo.save(newLock);
    }

    // ----------------------------------------------------------
    // UNLOCK SEAT (only by same user)
    // ----------------------------------------------------------
    public void unlockSeat(Long showId, Long seatId, Long userId) {

        var lock = lockRepo.findByShowTimeIdAndSeatId(showId, seatId)
                .orElseThrow(() -> new RuntimeException("Lock not found"));

        if (!lock.getUser().getId().equals(userId)) {
            throw new RuntimeException("You do not own this lock.");
        }

        lockRepo.delete(lock);
    }

    // ----------------------------------------------------------
    // CLEANUP EXPIRED LOCKS
    // ----------------------------------------------------------
    public void cleanupExpiredLocks() {
        List<SeatLock> expired = lockRepo.findByExpiresAtBefore(LocalDateTime.now());
        if (!expired.isEmpty()) {
            lockRepo.deleteAll(expired);
        }
    }

    public Map<String, List<String>> getAvailability(Long showId) {

    cleanupExpiredLocks();

    // Locked seats
    List<String> locked = lockRepo.findByShowTimeId(showId).stream()
            .map(l -> l.getSeat().getSeatCode())
            .toList();

    // Booked seats
    List<String> booked = bookedRepo.findAllBookedSeatCodes(showId);

    Map<String, List<String>> map = new HashMap<>();
    map.put("locked", locked);
    map.put("booked", booked);

    return map;
}

}
