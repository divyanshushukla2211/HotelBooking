package com.example.Hotelbooking.Service;

import com.example.Hotelbooking.Models.Booking;
import com.example.Hotelbooking.Models.Payment;
import com.example.Hotelbooking.Models.PaymentStatus;
import com.example.Hotelbooking.Models.Promotion;
import com.example.Hotelbooking.Repository.BookingRepository;
import com.example.Hotelbooking.Repository.PaymentRepository;
import com.example.Hotelbooking.Repository.PromotionRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final PromotionRepository promotionRepository;

    public PaymentService(PaymentRepository paymentRepository, BookingRepository bookingRepository,
            PromotionRepository promotionRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.promotionRepository = promotionRepository;
    }

    public Optional<Payment> getPaymentByBookingId(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId);
    }

    public Payment processPayment(Long bookingId, Double amount, String promoCode) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        double finalAmount = amount != null ? amount : calculateBookingAmount(booking);
        Promotion promotion = null;

        if (promoCode != null && !promoCode.isBlank()) {
            promotion = promotionRepository.findByCodeAndUsers_Id(promoCode, booking.getUser().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Promotion not found for user: " + promoCode));
            if (Boolean.FALSE.equals(promotion.getActive())) {
                throw new IllegalStateException("Promotion is not active: " + promoCode);
            }
            if (promotion.getDiscountPercentage() != null) {
                finalAmount = finalAmount * (1 - promotion.getDiscountPercentage() / 100.0);
            }
        }

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(finalAmount);
        payment.setPaymentDate(LocalDate.now());
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPromotion(promotion);

        return paymentRepository.save(payment);
    }

    private double calculateBookingAmount(Booking booking) {
        if (booking.getRoom() == null || booking.getRoom().getPrice() == null) {
            return 0.0;
        }
        return booking.getRoom().getPrice();
    }
}
