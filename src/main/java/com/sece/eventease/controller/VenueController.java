package com.sece.eventease.controller;

import com.sece.eventease.entity.Venue;
import com.sece.eventease.entity.VenueRequest;
import com.sece.eventease.service.VenueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class VenueController {

    private final VenueService venueService;

    // Venues CRUD
    @GetMapping("/venues")
    public ResponseEntity<List<Venue>> getAllVenues() {
        return ResponseEntity.ok(venueService.getAllVenues());
    }

    @PostMapping("/venues")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Venue> addVenue(@RequestBody Venue venueData) {
        return ResponseEntity.ok(venueService.addVenue(venueData));
    }

    @PutMapping("/venues/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Venue> updateVenue(@PathVariable String id, @RequestBody Venue venueData) {
        return ResponseEntity.ok(venueService.updateVenue(id, venueData));
    }

    @DeleteMapping("/venues/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Map<String, String>> deleteVenue(@PathVariable String id) {
        venueService.deleteVenue(id);
        return ResponseEntity.ok(Map.of("id", id));
    }

    // Venue Requests
    @GetMapping("/venue-requests")
    public ResponseEntity<List<VenueRequest>> getAllVenueRequests() {
        return ResponseEntity.ok(venueService.getAllVenueRequests());
    }

    @PostMapping("/venue-requests")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'EVENT_MANAGER', 'STUDENT')")
    public ResponseEntity<VenueRequest> submitVenueRequest(@RequestBody VenueRequest data) {
        return ResponseEntity.ok(venueService.submitVenueRequest(data));
    }

    @PutMapping("/venue-requests/{requestId}/approve")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<VenueRequest> approveVenueRequest(
            @PathVariable String requestId,
            @RequestBody(required = false) Map<String, String> payload) {
        String approverName = payload != null ? payload.get("approverName") : null;
        return ResponseEntity.ok(venueService.approveVenueRequest(requestId, approverName));
    }

    @PutMapping("/venue-requests/{requestId}/reject")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<VenueRequest> rejectVenueRequest(
            @PathVariable String requestId,
            @RequestBody(required = false) Map<String, String> payload) {
        String reason = payload != null ? payload.get("reason") : null;
        String approverName = payload != null ? payload.get("approverName") : null;
        return ResponseEntity.ok(venueService.rejectVenueRequest(requestId, reason, approverName));
    }
}
