package com.example.booking.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.booking.entity.Booking;
import com.example.booking.entity.PaymentTransaction;
import com.example.booking.service.BookingService;
import com.example.booking.service.NotificationService;
import com.example.booking.service.PaymentService;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final NotificationService notificationService;

    public PaymentController(BookingService bookingService,
                             PaymentService paymentService,
                             NotificationService notificationService) {
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.notificationService = notificationService;
    }

    @PostMapping("/pay")
    public ResponseEntity<?> pay(@RequestParam String bookingRef) {

        var opt = bookingService.findByRef(bookingRef);

        if (opt.isEmpty())
            return ResponseEntity.badRequest().body("Booking not found");

        Booking booking = opt.get();

        if ("PAID".equals(booking.getPaymentStatus()))
            return ResponseEntity.badRequest().body("Already paid");

        // 🔥 Step-1: Process payment
        PaymentTransaction tx = paymentService.processPayment(booking, booking.getTotalAmount());

        if ("SUCCESS".equals(tx.getStatus())) {

            // 🔥 Step-2: Convert locked seats → permanent booked seats
            bookingService.convertLocksToBookedSeats(booking);

            // 🔥 Step-3: Mark booking as paid
            bookingService.markPaid(booking);

            // 🔥 Step-4: Send confirmation
            notificationService.sendBookingConfirmation(booking);

            return ResponseEntity.ok(tx);
        }

        // Payment failure
        bookingService.markFailed(booking);
        return ResponseEntity.status(402).body(tx);
    }

    @PostMapping("/createOrder")
    public ResponseEntity<?> createOrder(@RequestParam String bookingRef) {
        try {
            return ResponseEntity.ok(paymentService.createRazorpayOrder(bookingRef));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body("Order creation failed: " + e.getMessage());
        }
    }
}
