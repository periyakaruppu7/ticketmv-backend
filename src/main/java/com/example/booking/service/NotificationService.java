package com.example.booking.service;

import com.example.booking.entity.Booking;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class NotificationService {

    private final JavaMailSender mailSender;

    public NotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendBookingConfirmation(Booking booking) {
        try {
            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, true);

            helper.setTo(booking.getUser().getUsername());  // email = username
            helper.setSubject("🎬 Booking Confirmed: " + booking.getBookingRef());

            String seats = booking.getBookedSeats().stream()
                    .map(bs -> bs.getSeat().getSeatCode())
                    .toList()
                    .toString();

            String html = """
                <div style='font-family:Arial;padding:20px;border:1px solid #ddd;border-radius:10px;'>
                    <h2 style='color:#2E86C1;'>🎉 Your Ticket is Confirmed!</h2>

                    <p>Hello <b>%s</b>,</p>

                    <p>Your movie ticket booking has been successfully confirmed.</p>

                    <h3>Booking Details:</h3>
                    <ul>
                        <li><b>Booking Ref:</b> %s</li>
                        <li><b>Movie:</b> %s</li>
                        <li><b>Theater:</b> %s</li>
                        <li><b>Screen:</b> %s</li>
                        <li><b>Seats:</b> %s</li>
                        <li><b>Total Paid:</b> ₹%.2f</li>
                    </ul>

                    <p>Show Time: <b>%s</b></p>

                    <br/>
                    <p>Enjoy your movie! 🍿</p>
                </div>
            """.formatted(
                    booking.getUser().getFullName(),
                    booking.getBookingRef(),
                    booking.getShowTime().getMovie().getTitle(),
                    booking.getShowTime().getScreen().getTheater().getName(),
                    booking.getShowTime().getScreen().getName(),
                    seats,
                    booking.getTotalAmount(),
                    booking.getShowTime().getStartTime().toString()
            );

            helper.setText(html, true); // enable HTML
            mailSender.send(mime);

        } catch (Exception e) {
            System.out.println("Mail send failed: " + e.getMessage());
        }
    }
}
