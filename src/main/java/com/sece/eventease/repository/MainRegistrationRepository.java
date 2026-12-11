package com.sece.eventease.repository;

import com.sece.eventease.entity.MainRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MainRegistrationRepository extends JpaRepository<MainRegistration, String> {

    Optional<MainRegistration> findByMainEventIdAndStudentIdAndRegistrationStatus(
            String mainEventId, String studentId, String registrationStatus);

    @Query("SELECT m FROM MainRegistration m WHERE UPPER(m.entryTicketId) = UPPER(:code) " +
           "OR UPPER(m.registerNumber) = UPPER(:code) OR UPPER(m.id) = UPPER(:code)")
    Optional<MainRegistration> findByCodeOrRegisterNumber(@Param("code") String code);
}
