package com.sece.eventease.repository;

import com.sece.eventease.entity.EntryLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntryLogRepository extends JpaRepository<EntryLog, String> {
}
