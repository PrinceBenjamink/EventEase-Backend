package com.sece.eventease.controller;

import com.sece.eventease.entity.MainEvent;
import com.sece.eventease.entity.SubEvent;
import com.sece.eventease.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    // Main Events
    @GetMapping("/main-events")
    public ResponseEntity<List<MainEvent>> getAllMainEvents() {
        return ResponseEntity.ok(eventService.getAllMainEvents());
    }

    @GetMapping("/main-events/{id}")
    public ResponseEntity<MainEvent> getMainEventById(@PathVariable String id) {
        return ResponseEntity.ok(eventService.getMainEventById(id));
    }

    @PostMapping("/main-events")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<MainEvent> createMainEvent(@RequestBody MainEvent data) {
        return ResponseEntity.ok(eventService.createMainEvent(data));
    }

    @PutMapping("/main-events/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<MainEvent> updateMainEvent(@PathVariable String id, @RequestBody MainEvent data) {
        return ResponseEntity.ok(eventService.updateMainEvent(id, data));
    }

    @DeleteMapping("/main-events/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Map<String, String>> deleteMainEvent(@PathVariable String id) {
        eventService.deleteMainEvent(id);
        return ResponseEntity.ok(Map.of("id", id));
    }

    // Sub Events
    @GetMapping("/sub-events")
    public ResponseEntity<List<SubEvent>> getAllSubEvents(
            @RequestParam(required = false) String mainEventId) {
        if (mainEventId != null && !mainEventId.isBlank()) {
            return ResponseEntity.ok(eventService.getSubEventsByMainEvent(mainEventId));
        }
        return ResponseEntity.ok(eventService.getAllSubEvents());
    }

    @PostMapping("/sub-events")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'EVENT_MANAGER')")
    public ResponseEntity<SubEvent> createSubEvent(@RequestBody SubEvent data) {
        return ResponseEntity.ok(eventService.createSubEvent(data));
    }

    @PutMapping("/sub-events/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'EVENT_MANAGER')")
    public ResponseEntity<SubEvent> updateSubEvent(@PathVariable String id, @RequestBody SubEvent data) {
        return ResponseEntity.ok(eventService.updateSubEvent(id, data));
    }

    @DeleteMapping("/sub-events/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'EVENT_MANAGER')")
    public ResponseEntity<Map<String, String>> deleteSubEvent(@PathVariable String id) {
        eventService.deleteSubEvent(id);
        return ResponseEntity.ok(Map.of("id", id));
    }
}
