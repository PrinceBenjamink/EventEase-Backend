package com.sece.eventease.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(length = 40)
    private String time;

    @Column(length = 30)
    private String type; // success, info, warning

    @Column(length = 40)
    private String role; // all, super_admin, event_manager, student

    @JsonProperty("read")
    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private Boolean read = false;
}
