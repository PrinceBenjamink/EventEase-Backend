package com.sece.eventease.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        boolean dbUp = false;
        try (Connection conn = dataSource.getConnection()) {
            dbUp = conn.isValid(2);
        } catch (Exception ignored) {
        }

        return ResponseEntity.ok(Map.of(
                "status", dbUp ? "UP" : "DEGRADED",
                "service", "EventEase 2.0 Backend",
                "college", "Sri Eshwar College of Engineering",
                "database", dbUp ? "MySQL Connected" : "Disconnected",
                "timestamp", Instant.now().toString()
        ));
    }
}
