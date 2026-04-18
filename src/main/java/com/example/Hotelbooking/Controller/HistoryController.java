package com.example.Hotelbooking.Controller;

import com.example.Hotelbooking.Models.Booking;
import com.example.Hotelbooking.Service.GetHistoryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/history")
public class HistoryController {

    private final GetHistoryService getHistoryService;

    public HistoryController(GetHistoryService getHistoryService) {
        this.getHistoryService = getHistoryService;
    }

    @GetMapping
    public List<Booking> getAllHistory() {
        return getHistoryService.getAllHistory();
    }

    @GetMapping("/user/{userId}")
    public List<Booking> getUserHistory(@PathVariable Long userId) {
        return getHistoryService.getHistoryForUser(userId);
    }
}
