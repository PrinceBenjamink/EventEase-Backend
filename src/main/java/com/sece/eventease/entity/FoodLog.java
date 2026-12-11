package com.sece.eventease.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "food_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FoodLog {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 64)
    private String ticketId;

    @Column(nullable = false, length = 120)
    private String studentName;

    @Column(nullable = false, length = 20)
    private String registerNumber;

    @Column(length = 40)
    private String timestamp;

    @Column(length = 40)
    private String status;

    @Column(length = 120)
    private String staffName;
}
