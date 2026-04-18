package com.example.Hotelbooking.Controller;

import com.example.Hotelbooking.Models.*;
import com.example.Hotelbooking.Repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private final UserRepository userRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final PromotionRepository promotionRepository;
    private final PaymentRepository paymentRepository;

    public TestController(UserRepository userRepository, HotelRepository hotelRepository,
                         RoomRepository roomRepository, BookingRepository bookingRepository,
                         PromotionRepository promotionRepository, PaymentRepository paymentRepository) {
        this.userRepository = userRepository;
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.promotionRepository = promotionRepository;
        this.paymentRepository = paymentRepository;
    }

    // Populate sample data for testing
    @PostMapping("/populate-data")
    public ResponseEntity<String> populateSampleData() {
        try {
            // Create sample users
            User user1 = User.builder()
                    .name("John Doe")
                    .email("john@example.com")
                    .password("password123")
                    .role("USER")
                    .build();
            user1 = userRepository.save(user1);

            User user2 = User.builder()
                    .name("Jane Smith")
                    .email("jane@example.com")
                    .password("password123")
                    .role("USER")
                    .build();
            user2 = userRepository.save(user2);

            // Create sample hotels
            Hotels hotel1 = Hotels.builder()
                    .name("Grand Hotel")
                    .location("New York")
                    .rating("5-star")
                    .amenities(Arrays.asList("WiFi", "Pool", "Gym", "Restaurant"))
                    .build();
            hotel1 = hotelRepository.save(hotel1);

            Hotels hotel2 = Hotels.builder()
                    .name("City Inn")
                    .location("Los Angeles")
                    .rating("4-star")
                    .amenities(Arrays.asList("WiFi", "Breakfast", "Parking"))
                    .build();
            hotel2 = hotelRepository.save(hotel2);

            // Create sample rooms
            Rooms room1 = Rooms.builder()
                    .hotel(hotel1)
                    .roomNumber("101")
                    .type("Deluxe")
                    .price(200.0)
                    .available(true)
                    .build();
            room1 = roomRepository.save(room1);

            Rooms room2 = Rooms.builder()
                    .hotel(hotel1)
                    .roomNumber("102")
                    .type("Standard")
                    .price(150.0)
                    .available(true)
                    .build();
            room2 = roomRepository.save(room2);

            Rooms room3 = Rooms.builder()
                    .hotel(hotel2)
                    .roomNumber("201")
                    .type("Suite")
                    .price(300.0)
                    .available(true)
                    .build();
            room3 = roomRepository.save(room3);

            // Create sample promotion
            Promotion promotion = Promotion.builder()
                    .code("SUMMER2024")
                    .description("Summer discount 20%")
                    .discountPercentage(20.0)
                    .active(true)
                    .validFrom(LocalDate.now().minusDays(1))
                    .validTo(LocalDate.now().plusDays(30))
                    .build();
            promotion = promotionRepository.save(promotion);

            // Create sample booking
            Booking booking = Booking.builder()
                    .user(user1)
                    .room(room1)
                    .checkInDate(LocalDate.now().plusDays(1))
                    .checkOutDate(LocalDate.now().plusDays(3))
                    .status("CONFIRMED")
                    .build();
            booking = bookingRepository.save(booking);

            // Create sample payment
            Payment payment = Payment.builder()
                    .booking(booking)
                    .amount(400.0) // 2 nights * 200
                    .paymentDate(LocalDate.now())
                    .status(PaymentStatus.COMPLETED)
                    .promotion(promotion)
                    .build();
            paymentRepository.save(payment);

            return ResponseEntity.ok("Sample data populated successfully!");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error populating data: " + e.getMessage());
        }
    }

    // Clear all data
    @DeleteMapping("/clear-data")
    public ResponseEntity<String> clearAllData() {
        try {
            paymentRepository.deleteAll();
            bookingRepository.deleteAll();
            roomRepository.deleteAll();
            hotelRepository.deleteAll();
            promotionRepository.deleteAll();
            userRepository.deleteAll();
            return ResponseEntity.ok("All data cleared successfully!");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error clearing data: " + e.getMessage());
        }
    }

    // Get system status
    @GetMapping("/status")
    public ResponseEntity<SystemStatus> getSystemStatus() {
        SystemStatus status = new SystemStatus(
                userRepository.count(),
                hotelRepository.count(),
                roomRepository.count(),
                bookingRepository.count(),
                promotionRepository.count(),
                paymentRepository.count()
        );
        return ResponseEntity.ok(status);
    }

    // Test all endpoints with sample requests
    @GetMapping("/endpoints")
    public ResponseEntity<String> getAvailableEndpoints() {
        String endpoints = """
            === AUTHENTICATION ===
            POST /api/auth/register - Register new user
            POST /api/auth/login - Login user
            GET /api/auth/test - Test auth endpoints

            === USERS ===
            GET /api/users - Get all users
            GET /api/users/{id} - Get user by ID
            GET /api/users/email/{email} - Get user by email
            POST /api/users - Create user
            PUT /api/users/{id} - Update user
            DELETE /api/users/{id} - Delete user
            GET /api/users/{id}/bookings/count - Get user bookings count

            === HOTELS ===
            GET /api/hotels - Get all hotels
            GET /api/hotels/{id} - Get hotel by ID
            GET /api/hotels/search/location?location={location} - Search by location
            GET /api/hotels/search/name?name={name} - Search by name
            POST /api/hotels - Create hotel
            PUT /api/hotels/{id} - Update hotel
            DELETE /api/hotels/{id} - Delete hotel
            GET /api/hotels/{id}/rooms/count - Get hotel rooms count
            POST /api/hotels/{id}/amenities?amenity={amenity} - Add amenity
            DELETE /api/hotels/{id}/amenities?amenity={amenity} - Remove amenity

            === ROOMS ===
            GET /api/rooms - Get all rooms
            GET /api/rooms/{id} - Get room by ID
            GET /api/rooms/available - Get available rooms
            GET /api/rooms/available/hotel/{hotelId} - Get available rooms by hotel
            POST /api/rooms - Create room
            PUT /api/rooms/{id} - Update room
            DELETE /api/rooms/{id} - Delete room
            PUT /api/rooms/{id}/availability?available={true/false} - Update availability
            PUT /api/rooms/{id}/price?price={price} - Update price
            GET /api/rooms/price-range?minPrice={min}&maxPrice={max} - Get by price range

            === BOOKINGS ===
            GET /api/bookings/{id} - Get booking by ID
            GET /api/bookings/user/{userId} - Get user bookings
            POST /api/bookings - Create booking
            PUT /api/bookings/{id}/cancel - Cancel booking

            === PROMOTIONS ===
            GET /api/promotions - Get all promotions
            GET /api/promotions/{id} - Get promotion by ID
            GET /api/promotions/code/{code} - Get by code
            GET /api/promotions/active - Get active promotions
            POST /api/promotions - Create promotion
            PUT /api/promotions/{id} - Update promotion
            DELETE /api/promotions/{id} - Delete promotion
            PUT /api/promotions/{id}/status?active={true/false} - Update status
            GET /api/promotions/validate/{code} - Validate code

            === SEARCH ===
            GET /api/search/hotels?location={}&name={}&amenities={} - Search hotels
            GET /api/search/rooms?hotelId={}&location={}&minPrice={}&maxPrice={}&amenities={}&checkInDate={}&checkOutDate={} - Search rooms

            === PAYMENTS ===
            GET /api/payments - Get all payments
            GET /api/payments/{id} - Get payment by ID
            GET /api/payments/booking/{bookingId} - Get payments by booking
            POST /api/payments - Create payment
            PUT /api/payments/{id}/status?status={status} - Update status

            === TEST UTILITIES ===
            POST /api/test/populate-data - Populate sample data
            DELETE /api/test/clear-data - Clear all data
            GET /api/test/status - Get system status
            GET /api/test/endpoints - Show this list
            """;
        return ResponseEntity.ok(endpoints);
    }

    public static record SystemStatus(
            long userCount,
            long hotelCount,
            long roomCount,
            long bookingCount,
            long promotionCount,
            long paymentCount
    ) {}
}