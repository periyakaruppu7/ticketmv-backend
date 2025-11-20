package com.example.booking.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.example.booking.entity.*;
import com.example.booking.repository.*;
import com.example.booking.service.*;

import java.util.*;

@RestController
@RequestMapping("/seats")
public class SeatController {

    private final SeatRepository seatRepo;
    private final BookedSeatRepository bookedRepo;
    private final SeatLockService lockService;
    private final ShowTimeRepository showRepo;

    public SeatController(SeatRepository seatRepo, BookedSeatRepository bookedRepo,
                          SeatLockService lockService, ShowTimeRepository showRepo) {
        this.seatRepo = seatRepo;
        this.bookedRepo = bookedRepo;
        this.lockService = lockService;
        this.showRepo = showRepo;
    }

    @GetMapping("/screen/{screenId}")
    public List<Seat> list(@PathVariable Long screenId) {
        return seatRepo.findByScreenId(screenId);
    }

    @GetMapping("/show/{showId}/availability")
    public Map<String, Object> availability(@PathVariable Long showId) {

        var booked = bookedRepo.findByShowTimeId(showId);
        var locks = lockService.listLocksForShow(showId);

        return Map.of(
                "booked", booked.stream().map(b -> b.getSeat().getSeatCode()).toList(),
                "locked", locks.stream().map(l -> l.getSeat().getSeatCode()).toList()
        );
    }

    @PostMapping("/show/{showId}/lock")
    public ResponseEntity<?> lock(@PathVariable Long showId, @RequestParam Long seatId) {

        User me = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        ShowTime show = showRepo.findById(showId).orElseThrow();
        Seat seat = seatRepo.findById(seatId).orElseThrow();

        try {
            return ResponseEntity.ok(lockService.lockSeat(me, show, seat, 300));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/show/{showId}/unlock")
    public ResponseEntity<?> unlock(@PathVariable Long showId, @RequestParam Long seatId) {

        User me = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        try {
            lockService.unlockSeat(showId, seatId, me.getId());
            return ResponseEntity.ok("Unlocked");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
