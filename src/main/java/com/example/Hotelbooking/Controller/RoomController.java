package com.example.Hotelbooking.Controller;

import com.example.Hotelbooking.Models.Rooms;
import com.example.Hotelbooking.Repository.RoomRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomRepository roomRepository;

    public RoomController(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    // Get all rooms
    @GetMapping
    public List<Rooms> getAllRooms() {
        return roomRepository.findAll();
    }

    // Get room by ID
    @GetMapping("/{id}")
    public ResponseEntity<Rooms> getRoomById(@PathVariable Long id) {
        Optional<Rooms> room = roomRepository.findById(id);
        return room.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // Get available rooms
    @GetMapping("/available")
    public List<Rooms> getAvailableRooms() {
        return roomRepository.findByAvailableTrue();
    }

    // Get available rooms by hotel
    @GetMapping("/available/hotel/{hotelId}")
    public List<Rooms> getAvailableRoomsByHotel(@PathVariable Long hotelId) {
        return roomRepository.findByHotelIdAndAvailableTrue(hotelId);
    }

    // Create new room
    @PostMapping
    public Rooms createRoom(@RequestBody Rooms room) {
        return roomRepository.save(room);
    }

    // Update room
    @PutMapping("/{id}")
    public ResponseEntity<Rooms> updateRoom(@PathVariable Long id, @RequestBody Rooms roomDetails) {
        Optional<Rooms> optionalRoom = roomRepository.findById(id);
        if (optionalRoom.isPresent()) {
            Rooms room = optionalRoom.get();
            room.setRoomNumber(roomDetails.getRoomNumber());
            room.setType(roomDetails.getType());
            room.setPrice(roomDetails.getPrice());
            room.setAvailable(roomDetails.getAvailable());
            return ResponseEntity.ok(roomRepository.save(room));
        }
        return ResponseEntity.notFound().build();
    }

    // Delete room
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        if (roomRepository.existsById(id)) {
            roomRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // Update room availability
    @PutMapping("/{id}/availability")
    public ResponseEntity<Rooms> updateRoomAvailability(@PathVariable Long id, @RequestParam boolean available) {
        Optional<Rooms> optionalRoom = roomRepository.findById(id);
        if (optionalRoom.isPresent()) {
            Rooms room = optionalRoom.get();
            room.setAvailable(available);
            return ResponseEntity.ok(roomRepository.save(room));
        }
        return ResponseEntity.notFound().build();
    }

    // Update room price
    @PutMapping("/{id}/price")
    public ResponseEntity<Rooms> updateRoomPrice(@PathVariable Long id, @RequestParam Double price) {
        Optional<Rooms> optionalRoom = roomRepository.findById(id);
        if (optionalRoom.isPresent()) {
            Rooms room = optionalRoom.get();
            room.setPrice(price);
            return ResponseEntity.ok(roomRepository.save(room));
        }
        return ResponseEntity.notFound().build();
    }

    // Get rooms by price range
    @GetMapping("/price-range")
    public List<Rooms> getRoomsByPriceRange(@RequestParam Double minPrice, @RequestParam Double maxPrice) {
        return roomRepository.findAll().stream()
                .filter(room -> room.getPrice() >= minPrice && room.getPrice() <= maxPrice)
                .toList();
    }

    // Get room bookings count
    @GetMapping("/{id}/bookings/count")
    public ResponseEntity<Long> getRoomBookingsCount(@PathVariable Long id) {
        Optional<Rooms> room = roomRepository.findById(id);
        if (room.isPresent()) {
            return ResponseEntity.ok((long) room.get().getBookings().size());
        }
        return ResponseEntity.notFound().build();
    }
}