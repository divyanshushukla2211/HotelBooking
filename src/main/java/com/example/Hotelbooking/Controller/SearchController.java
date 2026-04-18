package com.example.Hotelbooking.Controller;

import com.example.Hotelbooking.Models.Hotels;
import com.example.Hotelbooking.Models.Rooms;
import com.example.Hotelbooking.Service.SearchService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/hotels")
    public List<Hotels> searchHotels(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) List<String> amenities) {
        return searchService.searchHotels(location, name, amenities);
    }

    @GetMapping("/rooms")
    public List<Rooms> searchRooms(
            @RequestParam(required = false) Long hotelId,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) List<String> amenities,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkInDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOutDate) {
        return searchService.searchAvailableRooms(hotelId, location, minPrice, maxPrice, amenities, checkInDate, checkOutDate);
    }
}
