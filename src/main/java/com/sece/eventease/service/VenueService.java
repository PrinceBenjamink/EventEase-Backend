package com.sece.eventease.service;

import com.sece.eventease.entity.SubEvent;
import com.sece.eventease.entity.Venue;
import com.sece.eventease.entity.VenueRequest;
import com.sece.eventease.exception.ApiException;
import com.sece.eventease.repository.SubEventRepository;
import com.sece.eventease.repository.VenueRepository;
import com.sece.eventease.repository.VenueRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VenueService {

    private final VenueRepository venueRepository;
    private final VenueRequestRepository venueRequestRepository;
    private final SubEventRepository subEventRepository;
    private final NotificationService notificationService;

    // Interval overlap rule: newStart < existingEnd && newEnd > existingStart
    public static boolean checkTimeOverlap(String start1, String end1, String start2, String end2) {
        int s1 = toMinutes(start1);
        int e1 = toMinutes(end1);
        int s2 = toMinutes(start2);
        int e2 = toMinutes(end2);
        return s1 < e2 && e1 > s2;
    }

    private static int toMinutes(String hhmm) {
        String[] parts = hhmm.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    // Venues CRUD
    public List<Venue> getAllVenues() {
        return venueRepository.findAll();
    }

    public Venue addVenue(Venue venueData) {
        venueData.setId("ven_" + System.currentTimeMillis());
        if (!StringUtils.hasText(venueData.getStatus())) venueData.setStatus("available");
        return venueRepository.save(venueData);
    }

    public Venue updateVenue(String id, Venue venueData) {
        Venue existing = venueRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Venue not found"));
        existing.setName(venueData.getName());
        existing.setType(venueData.getType());
        existing.setBuilding(venueData.getBuilding());
        existing.setFloor(venueData.getFloor());
        existing.setCapacity(venueData.getCapacity());
        if (venueData.getFacilities() != null) existing.setFacilities(venueData.getFacilities());
        existing.setDescription(venueData.getDescription());
        existing.setImage(venueData.getImage());
        if (StringUtils.hasText(venueData.getStatus())) existing.setStatus(venueData.getStatus());
        return venueRepository.save(existing);
    }

    public void deleteVenue(String id) {
        if (!venueRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Venue not found");
        }
        venueRepository.deleteById(id);
    }

    // Venue Requests
    public List<VenueRequest> getAllVenueRequests() {
        return venueRequestRepository.findAll();
    }

    @Transactional
    public VenueRequest submitVenueRequest(VenueRequest data) {
        List<VenueRequest> approvedSameDay = venueRequestRepository.findByVenueIdAndDateAndStatus(
                data.getVenueId(), data.getDate(), "approved");

        VenueRequest conflict = approvedSameDay.stream()
                .filter(r -> checkTimeOverlap(data.getStartTime(), data.getEndTime(), r.getStartTime(), r.getEndTime()))
                .findFirst()
                .orElse(null);

        if (conflict != null) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Slot conflict! Venue is already approved for \"" + conflict.getSubEventName() +
                    "\" (" + conflict.getStartTime() + " - " + conflict.getEndTime() + ").");
        }

        data.setId("vr_" + System.currentTimeMillis());
        data.setStatus("pending");
        data.setApprovedBy(null);
        data.setApprovalDate(null);
        data.setRejectionReason(null);
        data.setCreatedAt(LocalDate.now().toString());

        VenueRequest saved = venueRequestRepository.save(data);

        if (StringUtils.hasText(data.getSubEventId())) {
            subEventRepository.findById(data.getSubEventId()).ifPresent(se -> {
                se.setVenueId(data.getVenueId());
                se.setVenueName(data.getVenueName());
                se.setEventDate(data.getDate());
                se.setStartTime(data.getStartTime());
                se.setEndTime(data.getEndTime());
                se.setVenueStatus("pending_venue");
                se.setStatus("pending_venue");
                subEventRepository.save(se);
            });
        }

        String actor = StringUtils.hasText(data.getManagerName()) ? data.getManagerName() : data.getRequesterName();
        String targetName = StringUtils.hasText(data.getSubEventName()) ? data.getSubEventName() : "Campus Event";
        notificationService.push(
                "New Venue Request",
                actor + " requested " + data.getVenueName() + " for \"" + targetName + "\".",
                "warning",
                "super_admin"
        );

        return saved;
    }

    @Transactional
    public VenueRequest approveVenueRequest(String requestId, String approverName) {
        VenueRequest target = venueRequestRepository.findById(requestId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Request not found"));

        List<VenueRequest> approvedSameDay = venueRequestRepository.findByVenueIdAndDateAndStatus(
                target.getVenueId(), target.getDate(), "approved");

        VenueRequest conflict = approvedSameDay.stream()
                .filter(r -> !r.getId().equals(requestId))
                .filter(r -> checkTimeOverlap(target.getStartTime(), target.getEndTime(), r.getStartTime(), r.getEndTime()))
                .findFirst()
                .orElse(null);

        if (conflict != null) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Cannot approve: Slot already confirmed for \"" + conflict.getSubEventName() +
                    "\" (" + conflict.getStartTime() + " - " + conflict.getEndTime() + ").");
        }

        target.setStatus("approved");
        target.setApprovedBy(StringUtils.hasText(approverName) ? approverName : "Super Admin");
        target.setApprovalDate(LocalDate.now().toString());
        target.setRejectionReason(null);

        VenueRequest saved = venueRequestRepository.save(target);

        if (StringUtils.hasText(target.getSubEventId())) {
            subEventRepository.findById(target.getSubEventId()).ifPresent(se -> {
                se.setVenueStatus("venue_approved");
                se.setStatus("published");
                subEventRepository.save(se);
            });
        }

        notificationService.push(
                "Venue Request Approved",
                "Venue " + target.getVenueName() + " approved for \"" + target.getSubEventName() + "\". Event is now published!",
                "success",
                "event_manager"
        );

        return saved;
    }

    @Transactional
    public VenueRequest rejectVenueRequest(String requestId, String reason, String approverName) {
        VenueRequest target = venueRequestRepository.findById(requestId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Request not found"));

        target.setStatus("rejected");
        target.setApprovedBy(StringUtils.hasText(approverName) ? approverName : "Super Admin");
        target.setApprovalDate(LocalDate.now().toString());
        String finalReason = StringUtils.hasText(reason) ? reason : "Venue unavailable or reserved.";
        target.setRejectionReason(finalReason);

        VenueRequest saved = venueRequestRepository.save(target);

        if (StringUtils.hasText(target.getSubEventId())) {
            subEventRepository.findById(target.getSubEventId()).ifPresent(se -> {
                se.setVenueStatus("venue_rejected");
                se.setStatus("pending_venue");
                subEventRepository.save(se);
            });
        }

        notificationService.push(
                "Venue Request Rejected",
                "Venue request for \"" + target.getSubEventName() + "\" was denied. Reason: " + finalReason + ". You may request an alternate venue.",
                "warning",
                "event_manager"
        );

        return saved;
    }
}
