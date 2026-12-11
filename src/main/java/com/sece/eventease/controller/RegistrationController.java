package com.sece.eventease.controller;

import com.sece.eventease.entity.EntryLog;
import com.sece.eventease.entity.FoodLog;
import com.sece.eventease.entity.MainRegistration;
import com.sece.eventease.entity.SubRegistration;
import com.sece.eventease.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/registrations")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrationService;

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        return ResponseEntity.ok(Map.of(
                "mainRegistrations", registrationService.getAllMainRegistrations(),
                "subRegistrations", registrationService.getAllSubRegistrations(),
                "entryLogs", registrationService.getAllEntryLogs(),
                "foodLogs", registrationService.getAllFoodLogs()
        ));
    }

    @GetMapping("/main")
    public ResponseEntity<List<MainRegistration>> getMainRegistrations() {
        return ResponseEntity.ok(registrationService.getAllMainRegistrations());
    }

    @GetMapping("/sub")
    public ResponseEntity<List<SubRegistration>> getSubRegistrations() {
        return ResponseEntity.ok(registrationService.getAllSubRegistrations());
    }

    @GetMapping("/entry-logs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'REGISTRATION_STAFF')")
    public ResponseEntity<List<EntryLog>> getEntryLogs() {
        return ResponseEntity.ok(registrationService.getAllEntryLogs());
    }

    @GetMapping("/food-logs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FOOD_STAFF')")
    public ResponseEntity<List<FoodLog>> getFoodLogs() {
        return ResponseEntity.ok(registrationService.getAllFoodLogs());
    }

    @PostMapping("/main")
    @PreAuthorize("hasAnyRole('STUDENT', 'SUPER_ADMIN')")
    public ResponseEntity<MainRegistration> registerMainEvent(@RequestBody Map<String, String> payload) {
        return ResponseEntity.ok(registrationService.registerForMainEvent(
                payload.get("mainEventId"),
                payload.get("studentId")
        ));
    }

    @PostMapping("/sub")
    @PreAuthorize("hasAnyRole('STUDENT', 'SUPER_ADMIN')")
    public ResponseEntity<SubRegistration> registerSubEvent(@RequestBody Map<String, String> payload) {
        return ResponseEntity.ok(registrationService.registerForSubEvent(
                payload.get("subEventId"),
                payload.get("studentId")
        ));
    }

    @PostMapping("/verify-entry")
    @PreAuthorize("hasAnyRole('REGISTRATION_STAFF', 'SUPER_ADMIN')")
    public ResponseEntity<MainRegistration> verifyEntry(@RequestBody Map<String, String> payload) {
        return ResponseEntity.ok(registrationService.verifyMainEventEntry(
                payload.get("codeOrRegNo"),
                payload.get("staffName")
        ));
    }

    @PostMapping("/verify-food")
    @PreAuthorize("hasAnyRole('FOOD_STAFF', 'SUPER_ADMIN')")
    public ResponseEntity<MainRegistration> verifyFood(@RequestBody Map<String, String> payload) {
        return ResponseEntity.ok(registrationService.verifyFoodDistribution(
                payload.get("codeOrRegNo"),
                payload.get("staffName")
        ));
    }

    @PostMapping("/mark-attendance")
    @PreAuthorize("hasAnyRole('EVENT_MANAGER', 'SUPER_ADMIN')")
    public ResponseEntity<SubRegistration> markSubAttendance(@RequestBody Map<String, String> payload) {
        return ResponseEntity.ok(registrationService.markSubEventAttendance(
                payload.get("subTicketOrRegNo"),
                payload.get("subEventId")
        ));
    }
}
