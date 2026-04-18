package com.example.Hotelbooking.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.stereotype.Service;

@Service
public class JwtAuthservice {

    public String generateToken(String subject) {
        String payload = subject + ":" + System.currentTimeMillis();
        return Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes(StandardCharsets.UTF_8));
    }

    public boolean validateToken(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        try {
            Base64.getUrlDecoder().decode(token);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
