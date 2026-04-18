package com.example.Hotelbooking.Repository;

import com.example.Hotelbooking.Models.Booking;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    List<Booking> findByRoomIdAndCheckOutDateGreaterThanAndCheckInDateLessThan(Long roomId, LocalDate checkInDate, LocalDate checkOutDate);
}
