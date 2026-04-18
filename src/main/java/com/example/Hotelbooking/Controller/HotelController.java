package com.example.Hotelbooking.Controller;

import com.example.Hotelbooking.Models.Hotels;
import com.example.Hotelbooking.Models.Rooms;
import com.example.Hotelbooking.Repository.HotelRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {

    private final HotelRepository hotelRepository;

    public HotelController(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    // Get all hotels
    @GetMapping
    public List<Hotels> getAllHotels() {
        return hotelRepository.findAll();
    }

    // Get hotel by ID
    @GetMapping("/{id}")
    public ResponseEntity<Hotels> getHotelById(@PathVariable Long id) {
        Optional<Hotels> hotel = hotelRepository.findById(id);
        return hotel.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // Search hotels by location
    @GetMapping("/search/location")
    public List<Hotels> searchHotelsByLocation(@RequestParam String location) {
        return hotelRepository.findByLocationIgnoreCaseContaining(location);
    }

    // Search hotels by name
    @GetMapping("/search/name")
    public List<Hotels> searchHotelsByName(@RequestParam String name) {
        return hotelRepository.findByNameIgnoreCaseContaining(name);
    }

    // Create new hotel
    @PostMapping
    public Hotels createHotel(@RequestBody Hotels hotel) {
        return hotelRepository.save(hotel);
    }

    // Update hotel
    @PutMapping("/{id}")
    public ResponseEntity<Hotels> updateHotel(@PathVariable Long id, @RequestBody Hotels hotelDetails) {
        Optional<Hotels> optionalHotel = hotelRepository.findById(id);
        if (optionalHotel.isPresent()) {
            Hotels hotel = optionalHotel.get();
            hotel.setName(hotelDetails.getName());
            hotel.setLocation(hotelDetails.getLocation());
            hotel.setRating(hotelDetails.getRating());
            hotel.setAmenities(hotelDetails.getAmenities());
            return ResponseEntity.ok(hotelRepository.save(hotel));
        }
        return ResponseEntity.notFound().build();
    }

    // Delete hotel
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHotel(@PathVariable Long id) {
        if (hotelRepository.existsById(id)) {
            hotelRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // Get hotel rooms count
    @GetMapping("/{id}/rooms/count")
    public ResponseEntity<Long> getHotelRoomsCount(@PathVariable Long id) {
        Optional<Hotels> hotel = hotelRepository.findById(id);
        if (hotel.isPresent()) {
            return ResponseEntity.ok((long) hotel.get().getRooms().size());
        }
        return ResponseEntity.notFound().build();
    }

    // Get vacant rooms by hotel ID
    @GetMapping("/{id}/vacant-rooms")
    public ResponseEntity<List<Rooms>> getVacantRoomsByHotelId(@PathVariable Long id) {
        if (hotelRepository.existsById(id)) {
            List<Rooms> vacantRooms = hotelRepository.findVacantRoomsByHotelId(id);
            return ResponseEntity.ok(vacantRooms);
        }
        return ResponseEntity.notFound().build();
    }

    // Add amenity to hotel
    @PostMapping("/{id}/amenities")
    public ResponseEntity<Hotels> addAmenity(@PathVariable Long id, @RequestParam String amenity) {
        Optional<Hotels> optionalHotel = hotelRepository.findById(id);
        if (optionalHotel.isPresent()) {
            Hotels hotel = optionalHotel.get();
            if (!hotel.getAmenities().contains(amenity)) {
                hotel.getAmenities().add(amenity);
                return ResponseEntity.ok(hotelRepository.save(hotel));
            }
            return ResponseEntity.badRequest().build(); // Amenity already exists
        }
        return ResponseEntity.notFound().build();
    }

    // Remove amenity from hotel
    @DeleteMapping("/{id}/amenities")
    public ResponseEntity<Hotels> removeAmenity(@PathVariable Long id, @RequestParam String amenity) {
        Optional<Hotels> optionalHotel = hotelRepository.findById(id);
        if (optionalHotel.isPresent()) {
            Hotels hotel = optionalHotel.get();
            if (hotel.getAmenities().remove(amenity)) {
                return ResponseEntity.ok(hotelRepository.save(hotel));
            }
            return ResponseEntity.badRequest().build(); // Amenity not found
        }
        return ResponseEntity.notFound().build();
    }
}