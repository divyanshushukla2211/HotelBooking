package com.example.Hotelbooking.Repository;

import com.example.Hotelbooking.Models.Hotels;
import com.example.Hotelbooking.Models.Rooms;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HotelRepository extends JpaRepository<Hotels, Long> {
    List<Hotels> findByLocationIgnoreCaseContaining(String location);
    List<Hotels> findByNameIgnoreCaseContaining(String name);

    @Query("SELECT r FROM Rooms r WHERE r.hotel.id = :hotelId AND r.available = true")
    List<Rooms> findVacantRoomsByHotelId(@Param("hotelId") Long hotelId);
}
