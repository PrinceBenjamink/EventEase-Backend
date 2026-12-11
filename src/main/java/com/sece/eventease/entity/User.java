package com.sece.eventease.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_user_email", columnList = "email", unique = true),
        @Index(name = "idx_user_role", columnList = "role")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 40)
    private String role; // super_admin, event_manager, student, registration_staff, food_staff

    @Column(length = 120)
    private String designation;

    @Column(length = 120)
    private String department;

    @Column(length = 30)
    private String year;

    @Column(length = 20)
    private String registerNumber;

    @Column(length = 50)
    private String staffId;

    @Column(length = 120)
    private String assignedGate;

    @Column(length = 120)
    private String assignedStation;

    @Column(length = 30)
    private String phone;

    @Column(length = 500)
    private String experience;

    @Column(nullable = false, length = 30)
    private String status; // approved, pending_approval, rejected, active, inactive

    @Column(length = 500)
    private String rejectionReason;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_assigned_main_events", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "main_event_id")
    @Builder.Default
    private List<String> assignedMainEventIds = new ArrayList<>();

    @Column(length = 30)
    private String registeredAt;

    @Column(length = 500)
    private String avatar;
}
