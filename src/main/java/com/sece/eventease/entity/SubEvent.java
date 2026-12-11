package com.sece.eventease.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sub_events", indexes = {
        @Index(name = "idx_subevent_main", columnList = "parentMainEventId")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubEvent {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 64)
    private String parentMainEventId;

    @Column(length = 200)
    private String parentMainEventName;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 500)
    private String banner;

    @Column(length = 20)
    private String eventDate;

    @Column(length = 10)
    private String startTime;

    @Column(length = 10)
    private String endTime;

    @Column(length = 64)
    private String venueId;

    @Column(length = 150)
    private String venueName;

    @Column(nullable = false, length = 30)
    private String venueStatus; // pending_venue, venue_approved, venue_rejected

    @Column(length = 64)
    private String assignedManagerId;

    @Column(length = 120)
    private String assignedManagerName;

    @Column(length = 30)
    private String participationType;

    @Column(length = 50)
    private String teamSize;

    @Column(nullable = false)
    private Integer maxParticipants;

    @Column(nullable = false)
    @Builder.Default
    private Integer registeredCount = 0;

    @Column(columnDefinition = "TEXT")
    private String rules;

    @Column(length = 20)
    private String registrationDeadline;

    @Column(nullable = false, length = 30)
    private String status; // pending_venue, published

    @Column(length = 50)
    private String attendanceSessionCode;
}
