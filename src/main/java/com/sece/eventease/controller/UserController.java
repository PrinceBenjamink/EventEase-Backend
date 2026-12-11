package com.sece.eventease.controller;

import com.sece.eventease.entity.User;
import com.sece.eventease.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(authService.getAllUsers());
    }

    @PutMapping("/{managerId}/approve-manager")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<User> approveManager(
            @PathVariable String managerId,
            @RequestBody(required = false) Map<String, String> payload) {
        String mainEventId = payload != null ? payload.get("assignedMainEventId") : null;
        return ResponseEntity.ok(authService.approveEventManager(managerId, mainEventId));
    }

    @PutMapping("/{managerId}/reject-manager")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<User> rejectManager(
            @PathVariable String managerId,
            @RequestBody(required = false) Map<String, String> payload) {
        String reason = payload != null ? payload.get("reason") : null;
        return ResponseEntity.ok(authService.rejectEventManager(managerId, reason));
    }

    @PostMapping("/staff")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<User> createStaff(@RequestBody User staffData) {
        return ResponseEntity.ok(authService.createStaffAccount(staffData));
    }

    @PatchMapping("/{staffId}/toggle-status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<User> toggleStaffStatus(@PathVariable String staffId) {
        return ResponseEntity.ok(authService.toggleStaffStatus(staffId));
    }
}
