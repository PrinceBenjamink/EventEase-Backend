package com.sece.eventease.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "venue_requests", indexes = {
        @Index(name = "idx_vr_venue_date", columnList = "venueId, date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VenueRequest {

    @Id
    @Column(length = 64)
    private String id;

    @Column(length = 64)
    private String subEventId;

    @Column(length = 200)
    private String subEventName;

    @Column(length = 64)
    private String mainEventId;

    @Column(nullable = false, length = 64)
    private String venueId;

    @Column(length = 150)
    private String venueName;

    @Column(length = 64)
    private String managerId;

    @Column(length = 120)
    private String managerName;

    @Column(length = 64)
    private String requesterId;

    @Column(length = 120)
    private String requesterName;

    @Column(nullable = false, length = 20)
    private String date;

    @Column(nullable = false, length = 10)
    private String startTime;

    @Column(nullable = false, length = 10)
    private String endTime;

    private Integer expectedParticipants;

    @Column(columnDefinition = "TEXT")
    private String purpose;

    @Column(columnDefinition = "TEXT")
    private String requirements;

    @Column(nullable = false, length = 30)
    private String status; // pending, approved, rejected

    @Column(length = 120)
    private String approvedBy;

    @Column(length = 20)
    private String approvalDate;

    @Column(length = 500)
    private String rejectionReason;

    @Column(length = 20)
    private String createdAt;
}
