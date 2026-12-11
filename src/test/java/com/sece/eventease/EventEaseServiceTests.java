package com.sece.eventease;

import com.sece.eventease.service.VenueService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EventEaseServiceTests {

    @Test
    void adjacentVenueSlotsShouldNotOverlap() {
        // 10:00-12:00 followed by 12:00-14:00 is allowed
        assertFalse(VenueService.checkTimeOverlap("10:00", "12:00", "12:00", "14:00"));
        assertFalse(VenueService.checkTimeOverlap("12:00", "14:00", "10:00", "12:00"));
    }

    @Test
    void overlappingVenueSlotsShouldBeDetected() {
        // 10:00-13:30 overlaps with 12:00-15:00
        assertTrue(VenueService.checkTimeOverlap("10:00", "13:30", "12:00", "15:00"));
        // Exact same slot overlaps
        assertTrue(VenueService.checkTimeOverlap("09:00", "13:00", "09:00", "13:00"));
        // Contained slot overlaps
        assertTrue(VenueService.checkTimeOverlap("11:00", "12:00", "10:00", "14:00"));
    }
}
