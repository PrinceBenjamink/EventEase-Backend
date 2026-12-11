package com.sece.eventease.controller;

import com.sece.eventease.dto.AuthResponse;
import com.sece.eventease.dto.LoginRequest;
import com.sece.eventease.dto.ManagerRegisterRequest;
import com.sece.eventease.dto.StudentRegisterRequest;
import com.sece.eventease.entity.User;
import com.sece.eventease.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/switch-role")
    public ResponseEntity<AuthResponse> switchRole(@RequestBody Map<String, String> payload) {
        return ResponseEntity.ok(authService.switchRole(payload.get("role")));
    }

    @PostMapping("/register-student")
    public ResponseEntity<AuthResponse> registerStudent(@Valid @RequestBody StudentRegisterRequest request) {
        return ResponseEntity.ok(authService.registerStudent(request));
    }

    @PostMapping("/register-manager")
    public ResponseEntity<User> registerManager(@Valid @RequestBody ManagerRegisterRequest request) {
        return ResponseEntity.ok(authService.registerEventManager(request));
    }
}
