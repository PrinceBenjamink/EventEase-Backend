package com.sece.eventease.repository;

import com.sece.eventease.entity.VenueRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VenueRequestRepository extends JpaRepository<VenueRequest, String> {
    List<VenueRequest> findByVenueIdAndDateAndStatus(String venueId, String date, String status);
}
