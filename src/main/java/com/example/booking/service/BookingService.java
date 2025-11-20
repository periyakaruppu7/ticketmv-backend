package com.example.booking.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.booking.entity.BookedSeat;
import com.example.booking.entity.Booking;
import com.example.booking.entity.Seat;
import com.example.booking.entity.ShowTime;
import com.example.booking.entity.User;
import com.example.booking.repository.BookedSeatRepository;
import com.example.booking.repository.BookingRepository;
import com.example.booking.repository.SeatLockRepository;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class BookingService {

    private final BookingRepository bookingRepo;
    private final BookedSeatRepository bookedSeatRepo;
    private final SeatLockRepository lockRepo;

    public BookingService(BookingRepository bookingRepo,
            BookedSeatRepository bookedSeatRepo,
            SeatLockRepository lockRepo) {
        this.bookingRepo = bookingRepo;
        this.bookedSeatRepo = bookedSeatRepo;
        this.lockRepo = lockRepo;
    }
@Transactional
public Booking createBooking(User user, ShowTime show, List<Seat> seats) {

    // STOP IF SHOWTIME IS EXPIRED
    if (show.getStartTime().isBefore(LocalDateTime.now())) {
        throw new RuntimeException("This showtime has already passed. Booking is not allowed.");
    }

    // 1️⃣ CHECK IF ANY SEAT IS ALREADY BOOKED
    List<String> seatCodes = seats.stream()
            .map(Seat::getSeatCode)
            .toList();

    List<String> alreadyBooked = bookedSeatRepo.findBookedSeatCodes(show.getId(), seatCodes);

    if (!alreadyBooked.isEmpty()) {
        throw new RuntimeException("Some seats are already booked: " + alreadyBooked);
    }

    // 2️⃣ CALCULATE AMOUNT
    double totalAmount = seats.stream()
            .mapToDouble(Seat::getPrice)
            .sum();

    // 3️⃣ CREATE BOOKING
    Booking booking = Booking.builder()
            .bookingRef(UUID.randomUUID().toString())
            .user(user)
            .showTime(show)
            .totalAmount(totalAmount)
            .paymentStatus("PENDING")
            .build();

    return bookingRepo.save(booking);
}


    @Transactional
    public void convertLocksToBookedSeats(Booking booking) {
        Long showId = booking.getShowTime().getId();
        Long userId = booking.getUser().getId();

        var locks = lockRepo.findByUserIdAndShowTimeId(userId, showId);

        for (var lock : locks) {
            BookedSeat bs = BookedSeat.builder()
                    .booking(booking)
                    .showTime(booking.getShowTime())
                    .seat(lock.getSeat())
                    .build();
            bookedSeatRepo.save(bs);
        }

        lockRepo.deleteAll(locks);
    }

    @Transactional
    public void markPaid(Booking booking) {
        booking.setPaymentStatus("PAID");
        bookingRepo.save(booking);
    }

    @Transactional
    public void markFailed(Booking booking) {
        booking.setPaymentStatus("FAILED");
        bookingRepo.save(booking);
    }

    @Transactional
    public void cancelBooking(Booking booking) {
        booking.setPaymentStatus("CANCELLED");
        booking.setCancelledAt(LocalDateTime.now());
        bookingRepo.save(booking);

        bookedSeatRepo.deleteAll(booking.getBookedSeats());
    }

    public Optional<Booking> findByRef(String ref) {
        return bookingRepo.findByBookingRef(ref);
    }

    public List<Booking> getUserBookings(Long userId) {
        return bookingRepo.findByUserId(userId);
    }

    public List<Booking> getByUser(Long userId) {
        return bookingRepo.findByUserId(userId);
    }

    public Booking updateBookingStatus(Booking booking, String status) {
        booking.setPaymentStatus(status);
        return bookingRepo.save(booking);
    }

}
