package com.example.Hotelbooking.Controller;

import com.example.Hotelbooking.Models.Promotion;
import com.example.Hotelbooking.Repository.PromotionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/promotions")
public class PromotionController {

    private final PromotionRepository promotionRepository;

    public PromotionController(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    // Get all promotions
    @GetMapping
    public List<Promotion> getAllPromotions() {
        return promotionRepository.findAll();
    }

    // Get promotion by ID
    @GetMapping("/{id}")
    public ResponseEntity<Promotion> getPromotionById(@PathVariable Long id) {
        Optional<Promotion> promotion = promotionRepository.findById(id);
        return promotion.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // Get promotion by code
    @GetMapping("/code/{code}")
    public ResponseEntity<Promotion> getPromotionByCode(@PathVariable String code) {
        Optional<Promotion> promotion = promotionRepository.findByCode(code);
        return promotion.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // Get active promotions
    @GetMapping("/active")
    public List<Promotion> getActivePromotions() {
        return promotionRepository.findAll().stream()
                .filter(Promotion::getActive)
                .filter(promotion -> {
                    LocalDate now = LocalDate.now();
                    return now.isAfter(promotion.getValidFrom().minusDays(1)) &&
                           now.isBefore(promotion.getValidTo().plusDays(1));
                })
                .toList();
    }

    // Create new promotion
    @PostMapping
    public Promotion createPromotion(@RequestBody Promotion promotion) {
        return promotionRepository.save(promotion);
    }

    // Update promotion
    @PutMapping("/{id}")
    public ResponseEntity<Promotion> updatePromotion(@PathVariable Long id, @RequestBody Promotion promotionDetails) {
        Optional<Promotion> optionalPromotion = promotionRepository.findById(id);
        if (optionalPromotion.isPresent()) {
            Promotion promotion = optionalPromotion.get();
            promotion.setCode(promotionDetails.getCode());
            promotion.setDescription(promotionDetails.getDescription());
            promotion.setDiscountPercentage(promotionDetails.getDiscountPercentage());
            promotion.setActive(promotionDetails.getActive());
            promotion.setValidFrom(promotionDetails.getValidFrom());
            promotion.setValidTo(promotionDetails.getValidTo());
            return ResponseEntity.ok(promotionRepository.save(promotion));
        }
        return ResponseEntity.notFound().build();
    }

    // Delete promotion
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePromotion(@PathVariable Long id) {
        if (promotionRepository.existsById(id)) {
            promotionRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // Activate/Deactivate promotion
    @PutMapping("/{id}/status")
    public ResponseEntity<Promotion> updatePromotionStatus(@PathVariable Long id, @RequestParam boolean active) {
        Optional<Promotion> optionalPromotion = promotionRepository.findById(id);
        if (optionalPromotion.isPresent()) {
            Promotion promotion = optionalPromotion.get();
            promotion.setActive(active);
            return ResponseEntity.ok(promotionRepository.save(promotion));
        }
        return ResponseEntity.notFound().build();
    }

    // Validate promotion code
    @GetMapping("/validate/{code}")
    public ResponseEntity<String> validatePromotionCode(@PathVariable String code) {
        Optional<Promotion> promotion = promotionRepository.findByCode(code);
        if (promotion.isPresent()) {
            Promotion p = promotion.get();
            if (!p.getActive()) {
                return ResponseEntity.badRequest().body("Promotion is not active");
            }
            LocalDate now = LocalDate.now();
            if (now.isBefore(p.getValidFrom()) || now.isAfter(p.getValidTo())) {
                return ResponseEntity.badRequest().body("Promotion is not valid for current date");
            }
            return ResponseEntity.ok("Promotion is valid. Discount: " + p.getDiscountPercentage() + "%");
        }
        return ResponseEntity.notFound().build();
    }

    // Get promotion usage count
    @GetMapping("/{id}/usage/count")
    public ResponseEntity<Long> getPromotionUsageCount(@PathVariable Long id) {
        Optional<Promotion> promotion = promotionRepository.findById(id);
        if (promotion.isPresent()) {
            return ResponseEntity.ok((long) promotion.get().getPayments().size());
        }
        return ResponseEntity.notFound().build();
    }
}