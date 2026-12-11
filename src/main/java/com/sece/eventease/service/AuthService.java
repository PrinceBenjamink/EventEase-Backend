package com.sece.eventease.service;

import com.sece.eventease.dto.AuthResponse;
import com.sece.eventease.dto.LoginRequest;
import com.sece.eventease.dto.ManagerRegisterRequest;
import com.sece.eventease.dto.StudentRegisterRequest;
import com.sece.eventease.entity.User;
import com.sece.eventease.exception.ApiException;
import com.sece.eventease.repository.UserRepository;
import com.sece.eventease.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final NotificationService notificationService;

    @Value("${app.demo-mode:true}")
    private boolean demoMode;

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password."));

        if (StringUtils.hasText(request.getPassword())) {
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
            }
        } else if (!demoMode) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password is required.");
        }

        validateLoginEligibility(user);

        String token = tokenProvider.generateToken(user.getId(), user.getEmail(), user.getRole());
        return new AuthResponse(token, user);
    }

    public AuthResponse switchRole(String role) {
        if (!demoMode) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Demo persona switching is disabled in production.");
        }
        User user = userRepository.findFirstByRoleAndStatusNotIn(role, List.of("pending_approval", "rejected", "inactive"))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No active demo user found for role: " + role));

        String token = tokenProvider.generateToken(user.getId(), user.getEmail(), user.getRole());
        return new AuthResponse(token, user);
    }

    public AuthResponse registerStudent(StudentRegisterRequest req) {
        String emailLower = req.getEmail().trim().toLowerCase();
        if (!emailLower.endsWith("@sece.ac.in") && !emailLower.contains("sece")) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Invalid institutional email! Students must use a valid Sri Eshwar College email address (@sece.ac.in).");
        }

        if (userRepository.existsByEmailIgnoreCase(emailLower)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "An account with this college email already exists. Please sign in.");
        }

        String rawPass = StringUtils.hasText(req.getPassword()) ? req.getPassword() : "password123";
        User student = User.builder()
                .id("usr_std_" + System.currentTimeMillis())
                .name(req.getName().trim())
                .registerNumber(req.getRegisterNumber().trim())
                .email(emailLower)
                .password(passwordEncoder.encode(rawPass))
                .department(req.getDepartment())
                .year(StringUtils.hasText(req.getYear()) ? req.getYear() : "1st Year")
                .phone(StringUtils.hasText(req.getPhone()) ? req.getPhone() : "+91 98765 00000")
                .role("student")
                .status("approved")
                .assignedMainEventIds(new ArrayList<>())
                .registeredAt(LocalDate.now().toString())
                .avatar("https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=250")
                .build();

        User saved = userRepository.save(student);
        String token = tokenProvider.generateToken(saved.getId(), saved.getEmail(), saved.getRole());
        return new AuthResponse(token, saved);
    }

    public User registerEventManager(ManagerRegisterRequest req) {
        String emailLower = req.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(emailLower)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }

        String rawPass = StringUtils.hasText(req.getPassword()) ? req.getPassword() : "password123";
        User manager = User.builder()
                .id("usr_mgr_" + System.currentTimeMillis())
                .name(req.getName().trim())
                .email(emailLower)
                .password(passwordEncoder.encode(rawPass))
                .role("event_manager")
                .designation(StringUtils.hasText(req.getDesignation()) ? req.getDesignation() : "Faculty Coordinator")
                .department(StringUtils.hasText(req.getDepartment()) ? req.getDepartment() : "Computer Science")
                .phone(StringUtils.hasText(req.getPhone()) ? req.getPhone() : "+91 98421 00000")
                .experience(StringUtils.hasText(req.getExperience()) ? req.getExperience() : "Event coordination experience")
                .status("pending_approval")
                .assignedMainEventIds(new ArrayList<>())
                .registeredAt(LocalDate.now().toString())
                .avatar("https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&q=80&w=250")
                .build();

        User saved = userRepository.save(manager);

        notificationService.push(
                "Event Manager Application Received",
                saved.getName() + " (" + saved.getDepartment() + ") applied for Event Manager role. Super Admin approval required.",
                "warning",
                "super_admin"
        );

        return saved;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User approveEventManager(String managerId, String assignedMainEventId) {
        User manager = userRepository.findById(managerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Manager not found"));

        manager.setStatus("approved");
        manager.setRejectionReason(null);
        if (StringUtils.hasText(assignedMainEventId) && !manager.getAssignedMainEventIds().contains(assignedMainEventId)) {
            manager.getAssignedMainEventIds().add(assignedMainEventId);
        }

        User saved = userRepository.save(manager);
        notificationService.push(
                "Event Manager Approved",
                saved.getName() + " has been approved as an Event Manager by Super Admin.",
                "success",
                "all"
        );
        return saved;
    }

    public User rejectEventManager(String managerId, String reason) {
        User manager = userRepository.findById(managerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Manager not found"));

        manager.setStatus("rejected");
        manager.setRejectionReason(StringUtils.hasText(reason) ? reason : "Application did not meet coordinator criteria.");
        return userRepository.save(manager);
    }

    public User createStaffAccount(User staffData) {
        if (userRepository.existsByEmailIgnoreCase(staffData.getEmail())) {
            throw new ApiException(HttpStatus.CONFLICT, "A user with this email already exists.");
        }
        staffData.setId("usr_stf_" + System.currentTimeMillis());
        staffData.setStatus("active");
        String rawPass = StringUtils.hasText(staffData.getPassword()) ? staffData.getPassword() : "password123";
        staffData.setPassword(passwordEncoder.encode(rawPass));
        if (!StringUtils.hasText(staffData.getAvatar())) {
            staffData.setAvatar("https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?auto=format&fit=crop&q=80&w=250");
        }
        return userRepository.save(staffData);
    }

    public User toggleStaffStatus(String staffId) {
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Staff not found"));
        staff.setStatus("active".equals(staff.getStatus()) ? "inactive" : "active");
        return userRepository.save(staff);
    }

    private void validateLoginEligibility(User user) {
        if ("event_manager".equals(user.getRole()) && "pending_approval".equals(user.getStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Your Event Manager registration is pending Super Admin approval. You will receive access once approved.");
        }
        if ("event_manager".equals(user.getRole()) && "rejected".equals(user.getStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Event Manager application was rejected by Super Admin: " +
                    (user.getRejectionReason() != null ? user.getRejectionReason() : "Not eligible"));
        }
        if ("inactive".equals(user.getStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your staff account is currently inactive. Contact Super Admin.");
        }
    }
}
