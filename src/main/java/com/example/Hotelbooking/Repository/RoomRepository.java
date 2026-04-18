package com.example.Hotelbooking.Repository;

import com.example.Hotelbooking.Models.Rooms;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomRepository extends JpaRepository<Rooms, Long> {
    List<Rooms> findByHotelIdAndAvailableTrue(Long hotelId);
    List<Rooms> findByAvailableTrue();
}
