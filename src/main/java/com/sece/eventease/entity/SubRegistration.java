package com.sece.eventease.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sub_registrations", indexes = {
        @Index(name = "idx_sreg_ticket", columnList = "ticketId", unique = true),
        @Index(name = "idx_sreg_sub_student", columnList = "subEventId, studentId")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubRegistration {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 64)
    private String parentMainEventId;

    @Column(nullable = false, length = 64)
    private String subEventId;

    @Column(length = 200)
    private String subEventName;

    @Column(length = 150)
    private String venueName;

    @Column(length = 20)
    private String eventDate;

    @Column(nullable = false, length = 64)
    private String studentId;

    @Column(nullable = false, length = 120)
    private String studentName;

    @Column(nullable = false, length = 20)
    private String registerNumber;

    @Column(length = 120)
    private String department;

    @Column(length = 150)
    private String email;

    @Column(nullable = false, unique = true, length = 64)
    private String ticketId; // QR Type 2

    @Column(nullable = false, length = 30)
    private String registrationStatus;

    @Column(nullable = false, length = 30)
    private String attendanceStatus; // not_marked, present

    @Column(length = 40)
    private String attendedAt;

    @Column(length = 20)
    private String registeredDate;
}
