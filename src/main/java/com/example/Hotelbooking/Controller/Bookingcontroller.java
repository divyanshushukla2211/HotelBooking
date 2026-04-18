package com.example.Hotelbooking.Controller;

import com.example.Hotelbooking.Models.Booking;
import com.example.Hotelbooking.Service.BookingService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class Bookingcontroller {

    private final BookingService bookingService;

    public Bookingcontroller(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBooking(@PathVariable Long id) {
        return bookingService.getBookingById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public List<Booking> getUserBookings(@PathVariable Long userId) {
        return bookingService.getBookingsByUser(userId);
    }

    @PostMapping
    public Booking createBooking(
            @RequestParam Long userId,
            @RequestParam Long roomId,
            @RequestBody BookingRequest request) {
        Booking booking = new Booking();
        booking.setCheckInDate(LocalDate.parse(request.checkInDate()));
        booking.setCheckOutDate(LocalDate.parse(request.checkOutDate()));
        return bookingService.createBooking(userId, roomId, booking);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Booking> cancelBooking(@PathVariable Long id) {
        Optional<Booking> cancelled = bookingService.cancelBooking(id);
        return cancelled.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    public static record BookingRequest(String checkInDate, String checkOutDate) {
    }
}
