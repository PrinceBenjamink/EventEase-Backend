package com.sece.eventease.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "main_registrations", indexes = {
        @Index(name = "idx_mreg_ticket", columnList = "entryTicketId", unique = true),
        @Index(name = "idx_mreg_regno", columnList = "registerNumber"),
        @Index(name = "idx_mreg_student_event", columnList = "studentId, mainEventId")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MainRegistration {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 64)
    private String mainEventId;

    @Column(length = 200)
    private String mainEventName;

    @Column(nullable = false, length = 64)
    private String studentId;

    @Column(nullable = false, length = 120)
    private String studentName;

    @Column(nullable = false, length = 20)
    private String registerNumber;

    @Column(length = 120)
    private String department;

    @Column(length = 30)
    private String year;

    @Column(length = 150)
    private String email;

    @Column(length = 30)
    private String phone;

    @Column(nullable = false, unique = true, length = 64)
    private String entryTicketId; // QR Type 1

    @Column(nullable = false, length = 30)
    private String registrationStatus; // confirmed, cancelled

    @Column(nullable = false, length = 30)
    private String entryStatus; // not_entered, entered

    @Column(length = 40)
    private String entryTimestamp;

    @Column(length = 120)
    private String entryStaffName;

    @Column(nullable = false, length = 30)
    private String foodStatus; // eligible, collected

    @Column(length = 40)
    private String foodCollectedAt;

    @Column(length = 120)
    private String foodStaffName;

    @Column(length = 20)
    private String registrationDate;
}
