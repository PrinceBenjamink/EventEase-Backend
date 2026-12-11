package com.sece.eventease.repository;

import com.sece.eventease.entity.SubRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubRegistrationRepository extends JpaRepository<SubRegistration, String> {

    List<SubRegistration> findBySubEventId(String subEventId);

    Optional<SubRegistration> findBySubEventIdAndStudentIdAndRegistrationStatus(
            String subEventId, String studentId, String registrationStatus);

    @Query("SELECT s FROM SubRegistration s WHERE s.subEventId = :subEventId AND " +
           "(UPPER(s.ticketId) = UPPER(:code) OR UPPER(s.registerNumber) = UPPER(:code) OR UPPER(s.id) = UPPER(:code))")
    Optional<SubRegistration> findBySubEventAndCodeOrRegisterNumber(
            @Param("subEventId") String subEventId,
            @Param("code") String code);
}
