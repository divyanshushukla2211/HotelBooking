package com.example.Hotelbooking.Configuration;

import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializationRunner implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseInitializationRunner(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<String> requiredTables = List.of(
            "users",
            "hotels",
            "rooms",
            "bookings",
            "payments",
            "promotions",
            "hotel_amenities"
        );

        List<String> existingTables = jdbcTemplate.queryForList(
            "SELECT LOWER(table_name) FROM information_schema.tables WHERE table_schema = DATABASE()",
            String.class);

        for (String table : requiredTables) {
            if (!existingTables.contains(table.toLowerCase())) {
                System.out.println("WARNING: required table '" + table + "' is missing. Hibernate should create it automatically if configured correctly.");
            }
        }
    }
}
