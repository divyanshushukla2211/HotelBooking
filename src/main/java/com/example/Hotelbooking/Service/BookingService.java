package com.example.Hotelbooking.Service;

import com.example.Hotelbooking.Models.Booking;
import com.example.Hotelbooking.Models.Rooms;
import com.example.Hotelbooking.Models.User;
import com.example.Hotelbooking.Repository.BookingRepository;
import com.example.Hotelbooking.Repository.RoomRepository;
import com.example.Hotelbooking.Repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository, RoomRepository roomRepository, UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }

    public List<Booking> getBookingsByUser(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    @Transactional
    public Booking createBooking(Long userId, Long roomId, Booking bookingRequest) {
        if (bookingRequest.getCheckInDate() == null || bookingRequest.getCheckOutDate() == null) {
            throw new IllegalArgumentException("Check-in and check-out dates are required");
        }
        if (!bookingRequest.getCheckInDate().isBefore(bookingRequest.getCheckOutDate())) {
            throw new IllegalArgumentException("Check-in date must be before check-out date");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        Rooms room = roomRepository.findById(roomId)
                .filter(Rooms::getAvailable)
                .orElseThrow(() -> new IllegalArgumentException("Room is not available: " + roomId));

        if (!isRoomAvailable(roomId, bookingRequest.getCheckInDate(), bookingRequest.getCheckOutDate())) {
            throw new IllegalStateException("Room is already booked for the requested dates");
        }

        bookingRequest.setUser(user);
        bookingRequest.setRoom(room);
        bookingRequest.setStatus("CONFIRMED");

        return bookingRepository.save(bookingRequest);
    }

    private boolean isRoomAvailable(Long roomId, LocalDate checkInDate, LocalDate checkOutDate) {
        return bookingRepository.findByRoomIdAndCheckOutDateGreaterThanAndCheckInDateLessThan(roomId, checkInDate, checkOutDate)
                .isEmpty();
    }

    @Transactional
    public Optional<Booking> cancelBooking(Long bookingId) {
        return bookingRepository.findById(bookingId).map(booking -> {
            booking.setStatus("CANCELLED");
            Rooms room = booking.getRoom();
            if (room != null) {
                room.setAvailable(true);
                roomRepository.save(room);
            }
            return bookingRepository.save(booking);
        });
    }
}
