package com.sece.eventease.service;

import com.sece.eventease.entity.*;
import com.sece.eventease.exception.ApiException;
import com.sece.eventease.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final MainRegistrationRepository mainRegistrationRepository;
    private final SubRegistrationRepository subRegistrationRepository;
    private final MainEventRepository mainEventRepository;
    private final SubEventRepository subEventRepository;
    private final UserRepository userRepository;
    private final EntryLogRepository entryLogRepository;
    private final FoodLogRepository foodLogRepository;
    private final NotificationService notificationService;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    public List<MainRegistration> getAllMainRegistrations() {
        return mainRegistrationRepository.findAll();
    }

    public List<SubRegistration> getAllSubRegistrations() {
        return subRegistrationRepository.findAll();
    }

    public List<EntryLog> getAllEntryLogs() {
        return entryLogRepository.findAll();
    }

    public List<FoodLog> getAllFoodLogs() {
        return foodLogRepository.findAll();
    }

    // 1. Student registers for Main Event (QR Type 1)
    @Transactional
    public MainRegistration registerForMainEvent(String mainEventId, String studentId) {
        MainEvent mainEvent = mainEventRepository.findById(mainEventId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Main Event not found"));

        if (mainEvent.getRegisteredCount() >= mainEvent.getCapacity()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Main event capacity is full!");
        }

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Student account not found"));

        if (mainRegistrationRepository
                .findByMainEventIdAndStudentIdAndRegistrationStatus(mainEventId, studentId, "confirmed")
                .isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "You are already registered for this Main Event!");
        }

        int randomCode = 1000 + (int) (Math.random() * 9000);
        String entryTicketId = "ME-ENTRY-INF27-" + randomCode;

        MainRegistration reg = MainRegistration.builder()
                .id("mreg_" + System.currentTimeMillis())
                .mainEventId(mainEvent.getId())
                .mainEventName(mainEvent.getName())
                .studentId(student.getId())
                .studentName(student.getName())
                .registerNumber(StringUtils.hasText(student.getRegisterNumber()) ? student.getRegisterNumber() : "711500000000")
                .department(student.getDepartment())
                .year(StringUtils.hasText(student.getYear()) ? student.getYear() : "3rd Year")
                .email(student.getEmail())
                .phone(StringUtils.hasText(student.getPhone()) ? student.getPhone() : "N/A")
                .entryTicketId(entryTicketId)
                .registrationStatus("confirmed")
                .entryStatus("not_entered")
                .foodStatus("eligible")
                .registrationDate(LocalDate.now().toString())
                .build();

        MainRegistration saved = mainRegistrationRepository.save(reg);

        mainEvent.setRegisteredCount(mainEvent.getRegisteredCount() + 1);
        mainEventRepository.save(mainEvent);

        notificationService.push(
                "Main Event Entry Pass Issued",
                "Your Entry QR #" + entryTicketId + " for " + mainEvent.getName() + " is ready.",
                "success",
                "student"
        );

        return saved;
    }

    // 2. Student registers for Sub-Event (QR Type 2)
    @Transactional
    public SubRegistration registerForSubEvent(String subEventId, String studentId) {
        SubEvent subEvent = subEventRepository.findById(subEventId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Sub-event not found"));

        if (!"published".equals(subEvent.getStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Sub-event is not open for registration.");
        }

        if (subEvent.getRegisteredCount() >= subEvent.getMaxParticipants()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This sub-event has reached maximum participant capacity.");
        }

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Student account not found"));

        if (subRegistrationRepository
                .findBySubEventIdAndStudentIdAndRegistrationStatus(subEventId, studentId, "confirmed")
                .isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "You have already registered for this sub-event!");
        }

        String prefix = StringUtils.hasText(subEvent.getName())
                ? subEvent.getName().split("\\s+")[0].replaceAll("[^A-Za-z]", "").toUpperCase()
                : "SE";
        if (prefix.isEmpty()) prefix = "SE";
        int randomSuffix = 1000 + (int) (Math.random() * 9000);
        String ticketId = "SE-TKT-" + prefix + "-" + randomSuffix;

        SubRegistration subReg = SubRegistration.builder()
                .id("sreg_" + System.currentTimeMillis())
                .parentMainEventId(subEvent.getParentMainEventId())
                .subEventId(subEvent.getId())
                .subEventName(subEvent.getName())
                .venueName(subEvent.getVenueName())
                .eventDate(subEvent.getEventDate())
                .studentId(student.getId())
                .studentName(student.getName())
                .registerNumber(StringUtils.hasText(student.getRegisterNumber()) ? student.getRegisterNumber() : "711500000000")
                .department(student.getDepartment())
                .email(student.getEmail())
                .ticketId(ticketId)
                .registrationStatus("confirmed")
                .attendanceStatus("not_marked")
                .registeredDate(LocalDate.now().toString())
                .build();

        SubRegistration saved = subRegistrationRepository.save(subReg);

        subEvent.setRegisteredCount(subEvent.getRegisteredCount() + 1);
        subEventRepository.save(subEvent);

        notificationService.push(
                "Sub-Event Registration Pass Issued",
                "Registered for \"" + subEvent.getName() + "\". Ticket #" + ticketId,
                "success",
                "student"
        );

        return saved;
    }

    // 3. Registration Staff verifies Main Event Gate Entry (QR Type 1)
    @Transactional
    public MainRegistration verifyMainEventEntry(String codeOrRegNo, String staffName) {
        String clean = codeOrRegNo == null ? "" : codeOrRegNo.trim().toUpperCase();
        MainRegistration reg = mainRegistrationRepository.findByCodeOrRegisterNumber(clean)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Invalid Entry QR / Register Number \"" + clean + "\". Student is not registered for the Main Event."));

        if ("cancelled".equals(reg.getRegistrationStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Registration for " + reg.getStudentName() + " was cancelled. Entry denied.");
        }

        if ("entered".equals(reg.getEntryStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "DUPLICATE ENTRY DETECTED! " + reg.getStudentName() + " (" + reg.getRegisterNumber() +
                    ") already entered at " + reg.getEntryTimestamp() + " (Verified by " + reg.getEntryStaffName() + ").");
        }

        String timestampStr = LocalDate.now() + " " + LocalTime.now().format(TIME_FMT);
        String resolvedStaff = StringUtils.hasText(staffName) ? staffName : "Gate Staff";

        reg.setEntryStatus("entered");
        reg.setEntryTimestamp(timestampStr);
        reg.setEntryStaffName(resolvedStaff);
        MainRegistration saved = mainRegistrationRepository.save(reg);

        EntryLog log = EntryLog.builder()
                .id("elog_" + System.currentTimeMillis())
                .ticketId(reg.getEntryTicketId())
                .studentName(reg.getStudentName())
                .registerNumber(reg.getRegisterNumber())
                .mainEvent(reg.getMainEventName())
                .timestamp(timestampStr)
                .status("Verified Entry")
                .staffName(resolvedStaff)
                .build();
        entryLogRepository.save(log);

        return saved;
    }

    // 4. Food Staff verifies Food Distribution Eligibility (QR Type 1)
    @Transactional
    public MainRegistration verifyFoodDistribution(String codeOrRegNo, String staffName) {
        String clean = codeOrRegNo == null ? "" : codeOrRegNo.trim().toUpperCase();
        MainRegistration reg = mainRegistrationRepository.findByCodeOrRegisterNumber(clean)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Invalid QR / Ticket ID \"" + clean + "\". Student has not registered for this college event."));

        if ("cancelled".equals(reg.getRegistrationStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Registration cancelled for " + reg.getStudentName() + ". Ineligible for food distribution.");
        }

        if ("collected".equals(reg.getFoodStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "ALREADY COLLECTED! Food was already distributed to " + reg.getStudentName() +
                    " at " + reg.getFoodCollectedAt() + " (Distributed by " + reg.getFoodStaffName() + "). Duplicate distribution blocked.");
        }

        String timestampStr = LocalDate.now() + " " + LocalTime.now().format(TIME_FMT);
        String resolvedStaff = StringUtils.hasText(staffName) ? staffName : "Food Counter Staff";

        reg.setFoodStatus("collected");
        reg.setFoodCollectedAt(timestampStr);
        reg.setFoodStaffName(resolvedStaff);
        MainRegistration saved = mainRegistrationRepository.save(reg);

        FoodLog log = FoodLog.builder()
                .id("flog_" + System.currentTimeMillis())
                .ticketId(reg.getEntryTicketId())
                .studentName(reg.getStudentName())
                .registerNumber(reg.getRegisterNumber())
                .timestamp(timestampStr)
                .status("Meal Distributed")
                .staffName(resolvedStaff)
                .build();
        foodLogRepository.save(log);

        return saved;
    }

    // 5. Event Manager marks Sub-event attendance (QR Type 2 / QR Type 3)
    @Transactional
    public SubRegistration markSubEventAttendance(String subTicketOrRegNo, String subEventId) {
        String clean = subTicketOrRegNo == null ? "" : subTicketOrRegNo.trim().toUpperCase();
        SubRegistration reg = subRegistrationRepository.findBySubEventAndCodeOrRegisterNumber(subEventId, clean)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Student ticket \"" + clean + "\" is NOT registered for this specific sub-event."));

        if ("present".equals(reg.getAttendanceStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Duplicate scan! " + reg.getStudentName() + " was already marked PRESENT at " + reg.getAttendedAt() + ".");
        }

        reg.setAttendanceStatus("present");
        reg.setAttendedAt(LocalTime.now().format(TIME_FMT));
        return subRegistrationRepository.save(reg);
    }
}
