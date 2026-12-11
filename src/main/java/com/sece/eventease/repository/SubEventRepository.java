package com.sece.eventease.repository;

import com.sece.eventease.entity.SubEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubEventRepository extends JpaRepository<SubEvent, String> {
    List<SubEvent> findByParentMainEventId(String parentMainEventId);
}
