package com.example.Hotelbooking.Service;

import com.example.Hotelbooking.Models.Booking;
import com.example.Hotelbooking.Repository.BookingRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class GetHistoryService {

    private final BookingRepository bookingRepository;

    public GetHistoryService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    public List<Booking> getHistoryForUser(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    public List<Booking> getAllHistory() {
        return bookingRepository.findAll();
    }
}
