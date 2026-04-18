package com.example.Hotelbooking.Service;

import com.example.Hotelbooking.Models.Hotels;
import com.example.Hotelbooking.Models.Rooms;
import com.example.Hotelbooking.Repository.BookingRepository;
import com.example.Hotelbooking.Repository.HotelRepository;
import com.example.Hotelbooking.Repository.RoomRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class SearchService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;

    public SearchService(HotelRepository hotelRepository, RoomRepository roomRepository, BookingRepository bookingRepository) {
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<Hotels> searchHotels(String location, String name, List<String> amenities) {
        List<Hotels> hotels = hotelRepository.findAll();

        if (name != null && !name.isBlank()) {
            hotels = hotelRepository.findByNameIgnoreCaseContaining(name);
        } else if (location != null && !location.isBlank()) {
            hotels = hotelRepository.findByLocationIgnoreCaseContaining(location);
        }

        if (amenities != null && !amenities.isEmpty()) {
            Set<String> requestedAmenitySet = amenities.stream()
                    .map(String::toLowerCase)
                    .collect(Collectors.toSet());
            hotels = hotels.stream()
                    .filter(hotel -> hotel.getAmenities() != null && hotel.getAmenities().stream()
                            .map(String::toLowerCase)
                            .collect(Collectors.toSet())
                            .containsAll(requestedAmenitySet))
                    .collect(Collectors.toList());
        }

        return hotels;
    }

    public List<Rooms> searchAvailableRooms(Long hotelId,
                                            String location,
                                            Double minPrice,
                                            Double maxPrice,
                                            List<String> amenities,
                                            LocalDate checkInDate,
                                            LocalDate checkOutDate) {
        List<Rooms> rooms = new ArrayList<>();

        if (hotelId != null) {
            rooms = roomRepository.findByHotelIdAndAvailableTrue(hotelId);
        } else if (location != null && !location.isBlank()) {
            List<Hotels> hotels = hotelRepository.findByLocationIgnoreCaseContaining(location);
            for (Hotels hotel : hotels) {
                rooms.addAll(roomRepository.findByHotelIdAndAvailableTrue(hotel.getId()));
            }
        } else {
            rooms = roomRepository.findByAvailableTrue();
        }

        if (minPrice != null || maxPrice != null) {
            rooms = rooms.stream()
                    .filter(room -> {
                        boolean minOk = minPrice == null || room.getPrice() >= minPrice;
                        boolean maxOk = maxPrice == null || room.getPrice() <= maxPrice;
                        return minOk && maxOk;
                    })
                    .collect(Collectors.toList());
        }

        if (amenities != null && !amenities.isEmpty()) {
            Set<String> requestedAmenitySet = amenities.stream()
                    .map(String::toLowerCase)
                    .collect(Collectors.toSet());
            rooms = rooms.stream()
                    .filter(room -> room.getHotel() != null && room.getHotel().getAmenities() != null &&
                            room.getHotel().getAmenities().stream()
                                    .map(String::toLowerCase)
                                    .collect(Collectors.toSet())
                                    .containsAll(requestedAmenitySet))
                    .collect(Collectors.toList());
        }

        if (checkInDate != null && checkOutDate != null) {
            rooms = rooms.stream()
                    .filter(room -> isRoomAvailable(room.getId(), checkInDate, checkOutDate))
                    .collect(Collectors.toList());
        }

        return rooms;
    }

    private boolean isRoomAvailable(Long roomId, LocalDate checkInDate, LocalDate checkOutDate) {
        if (checkInDate.isAfter(checkOutDate) || checkInDate.isEqual(checkOutDate)) {
            return false;
        }
        return bookingRepository.findByRoomIdAndCheckOutDateGreaterThanAndCheckInDateLessThan(roomId, checkInDate, checkOutDate)
                .isEmpty();
    }

    public Optional<Rooms> getRoom(Long id) {
        return roomRepository.findById(id);
    }
}
