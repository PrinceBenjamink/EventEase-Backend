package com.sece.eventease.service;

import com.sece.eventease.entity.MainEvent;
import com.sece.eventease.entity.SubEvent;
import com.sece.eventease.exception.ApiException;
import com.sece.eventease.repository.MainEventRepository;
import com.sece.eventease.repository.SubEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final MainEventRepository mainEventRepository;
    private final SubEventRepository subEventRepository;
    private final NotificationService notificationService;

    // Main Events
    public List<MainEvent> getAllMainEvents() {
        return mainEventRepository.findAll();
    }

    public MainEvent getMainEventById(String id) {
        return mainEventRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Main Event not found"));
    }

    public MainEvent createMainEvent(MainEvent data) {
        data.setId("me_" + System.currentTimeMillis());
        if (data.getRegisteredCount() == null) data.setRegisteredCount(0);
        if (data.getFoodDistributionEligible() == null) data.setFoodDistributionEligible(true);
        if (!StringUtils.hasText(data.getCreatedAt())) data.setCreatedAt(LocalDate.now().toString());
        if (!StringUtils.hasText(data.getStatus())) data.setStatus("published");

        MainEvent saved = mainEventRepository.save(data);
        notificationService.push(
                "New Main Event Created",
                "\"" + saved.getName() + "\" has been published by Super Admin.",
                "success",
                "all"
        );
        return saved;
    }

    public MainEvent updateMainEvent(String id, MainEvent data) {
        MainEvent existing = getMainEventById(id);
        existing.setName(data.getName());
        existing.setCategory(data.getCategory());
        existing.setDescription(data.getDescription());
        existing.setBanner(data.getBanner());
        existing.setStartDate(data.getStartDate());
        existing.setEndDate(data.getEndDate());
        existing.setRegistrationStartDate(data.getRegistrationStartDate());
        existing.setRegistrationDeadline(data.getRegistrationDeadline());
        existing.setLocation(data.getLocation());
        existing.setContactEmail(data.getContactEmail());
        existing.setContactPhone(data.getContactPhone());
        existing.setCapacity(data.getCapacity());
        existing.setRules(data.getRules());
        if (StringUtils.hasText(data.getStatus())) existing.setStatus(data.getStatus());
        if (data.getAssignedManagerIds() != null) existing.setAssignedManagerIds(data.getAssignedManagerIds());
        if (data.getFoodDistributionEligible() != null) {
            existing.setFoodDistributionEligible(data.getFoodDistributionEligible());
        }
        return mainEventRepository.save(existing);
    }

    public void deleteMainEvent(String id) {
        if (!mainEventRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Main Event not found");
        }
        mainEventRepository.deleteById(id);
    }

    // Sub Events
    public List<SubEvent> getAllSubEvents() {
        return subEventRepository.findAll();
    }

    public List<SubEvent> getSubEventsByMainEvent(String mainEventId) {
        return subEventRepository.findByParentMainEventId(mainEventId);
    }

    public SubEvent createSubEvent(SubEvent data) {
        data.setId("se_" + System.currentTimeMillis());
        if (data.getRegisteredCount() == null) data.setRegisteredCount(0);
        data.setVenueStatus("pending_venue");
        data.setStatus("pending_venue"); // Must receive venue approval before published!

        String prefix = StringUtils.hasText(data.getName())
                ? data.getName().replaceAll("[^A-Za-z]", "").toUpperCase()
                : "SE";
        prefix = prefix.substring(0, Math.min(4, prefix.length()));
        if (prefix.isEmpty()) prefix = "SE";
        int codeNum = 1000 + (int) (Math.random() * 9000);
        data.setAttendanceSessionCode("ATT-" + prefix + "-" + codeNum);

        SubEvent saved = subEventRepository.save(data);
        notificationService.push(
                "New Sub-Event Created",
                "\"" + saved.getName() + "\" created under " + saved.getParentMainEventName() + ". Venue clearance requested.",
                "info",
                "super_admin"
        );
        return saved;
    }

    public SubEvent updateSubEvent(String id, SubEvent data) {
        SubEvent existing = subEventRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Sub-event not found"));
        existing.setName(data.getName());
        existing.setCategory(data.getCategory());
        existing.setDescription(data.getDescription());
        existing.setBanner(data.getBanner());
        existing.setEventDate(data.getEventDate());
        existing.setStartTime(data.getStartTime());
        existing.setEndTime(data.getEndTime());
        existing.setVenueId(data.getVenueId());
        existing.setVenueName(data.getVenueName());
        existing.setParticipationType(data.getParticipationType());
        existing.setTeamSize(data.getTeamSize());
        existing.setMaxParticipants(data.getMaxParticipants());
        existing.setRules(data.getRules());
        existing.setRegistrationDeadline(data.getRegistrationDeadline());
        if (StringUtils.hasText(data.getVenueStatus())) existing.setVenueStatus(data.getVenueStatus());
        if (StringUtils.hasText(data.getStatus())) existing.setStatus(data.getStatus());
        return subEventRepository.save(existing);
    }

    public void deleteSubEvent(String id) {
        if (!subEventRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Sub-event not found");
        }
        subEventRepository.deleteById(id);
    }
}
