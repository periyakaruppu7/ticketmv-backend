package com.example.booking.controller;

import com.example.booking.entity.Booking;
import com.example.booking.entity.Seat;
import com.example.booking.entity.ShowTime;
import com.example.booking.entity.User;
import com.example.booking.repository.SeatLockRepository;
import com.example.booking.repository.SeatRepository;
import com.example.booking.repository.ShowTimeRepository;
import com.example.booking.service.BookingService;
import com.example.booking.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final SeatRepository seatRepo;
    private final ShowTimeRepository showRepo;
    private final UserService userService;
    private final SeatLockRepository lockRepo;

    public BookingController(BookingService bookingService,
            SeatRepository seatRepo,
            ShowTimeRepository showRepo,
            UserService userService,
            SeatLockRepository lockRepo) {
        this.bookingService = bookingService;
        this.seatRepo = seatRepo;
        this.showRepo = showRepo;
        this.userService = userService;
        this.lockRepo = lockRepo;
    }

    @PostMapping("/create")
    public ResponseEntity<?> create(
            @RequestParam Long showId,
            @RequestParam List<Long> seatIds) {

        // GET CURRENT USER
        Object principal = SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        if (!(principal instanceof User))
            return ResponseEntity.status(401).body("Login required");

        User user = (User) principal;
        Long uid = user.getId();

        ShowTime show = showRepo.findById(showId).orElseThrow();

        List<Seat> seats = seatIds.stream()
                .map(id -> seatRepo.findById(id).orElseThrow())
                .collect(Collectors.toList());

        // Validate locks
        for (Seat seat : seats) {
            var lockOpt = lockRepo.findByShowTimeIdAndSeatId(showId, seat.getId());
            if (lockOpt.isEmpty() || !lockOpt.get().getUser().getId().equals(uid)) {
                return ResponseEntity.badRequest().body(
                        "Seat not locked by user: " + seat.getSeatCode());
            }
        }

        //  No total calculation here — BookingService does it.
        Booking booking = bookingService.createBooking(user, show, seats);

        return ResponseEntity.ok(booking);
    }

    @GetMapping("/my")
    public ResponseEntity<?> myBookings() {

        Object principal = SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        if (!(principal instanceof User))
            return ResponseEntity.status(401).body("Login required");

        User user = (User) principal;

        return ResponseEntity.ok(bookingService.getByUser(user.getId()));
    }

}
