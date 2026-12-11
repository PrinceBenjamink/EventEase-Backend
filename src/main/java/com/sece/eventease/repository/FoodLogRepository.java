package com.sece.eventease.repository;

import com.sece.eventease.entity.FoodLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodLogRepository extends JpaRepository<FoodLog, String> {
}
