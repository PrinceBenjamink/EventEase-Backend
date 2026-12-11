package com.sece.eventease.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "main_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MainEvent {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 500)
    private String banner;

    @Column(nullable = false, length = 20)
    private String startDate;

    @Column(nullable = false, length = 20)
    private String endDate;

    @Column(length = 20)
    private String registrationStartDate;

    @Column(length = 20)
    private String registrationDeadline;

    @Column(length = 250)
    private String location;

    @Column(length = 120)
    private String contactEmail;

    @Column(length = 30)
    private String contactPhone;

    @Column(nullable = false)
    private Integer capacity;

    @Column(nullable = false)
    @Builder.Default
    private Integer registeredCount = 0;

    @Column(columnDefinition = "TEXT")
    private String rules;

    @Column(nullable = false, length = 30)
    private String status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "main_event_managers", joinColumns = @JoinColumn(name = "main_event_id"))
    @Column(name = "manager_id")
    @Builder.Default
    private List<String> assignedManagerIds = new ArrayList<>();

    @Column(nullable = false)
    @Builder.Default
    private Boolean foodDistributionEligible = true;

    @Column(length = 20)
    private String createdAt;
}
