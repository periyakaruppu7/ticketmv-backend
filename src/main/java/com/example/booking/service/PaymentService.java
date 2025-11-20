package com.example.booking.service;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.booking.entity.Booking;
import com.example.booking.entity.PaymentTransaction;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;

import java.util.HashMap;
import java.util.Map;

@Service
public class PaymentService {

    @Autowired
    private BookingService bookingService;

    @Value("${razorpay.key_id}")
    private String razorpayKey;

    @Value("${razorpay.key_secret}")
    private String razorpaySecret;

    public Map<String, Object> createRazorpayOrder(String bookingRef) throws Exception {

        Booking booking = bookingService.findByRef(bookingRef)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        // FIX: amount must be >= 100
        int amount = (int) (booking.getTotalAmount() * 100);

        if (amount < 100) {
            throw new RuntimeException("Amount must be at least ₹1");
        }

        RazorpayClient client = new RazorpayClient(razorpayKey, razorpaySecret);

        JSONObject orderReq = new JSONObject();
        orderReq.put("amount", amount);
        orderReq.put("currency", "INR");
        orderReq.put("receipt", bookingRef);

        Order order = client.orders.create(orderReq);

        Map<String, Object> res = new HashMap<>();
        res.put("orderId", order.get("id"));
        res.put("amount", amount);
        res.put("key", razorpayKey);
        res.put("bookingRef", bookingRef);

        return res;
    }

    public PaymentTransaction processPayment(Booking booking, Double amount) {

        // Create Transaction Object
        PaymentTransaction tx = new PaymentTransaction();
        tx.setBooking(booking);
        tx.setAmount(amount);
        tx.setStatus("SUCCESS"); // Razorpay handler ensures success
        tx.setTransactionId("TXN-" + System.currentTimeMillis());

        // Update booking status
        bookingService.updateBookingStatus(booking, "PAID");

        return tx;
    }

}
