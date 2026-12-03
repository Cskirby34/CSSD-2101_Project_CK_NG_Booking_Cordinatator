package com.studyroom.booking;

import static org.junit.jupiter.api.Assertions.*;

import com.studyroom.booking.model.TimeSlot;

import java.time.Duration;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class TimeSlotTest {
    private final LocalDateTime start =
            LocalDateTime.of(2026, 5, 1, 10, 0);

    @Test
    void rejectsNullEndpoints() {
        assertThrows(NullPointerException.class,
                () -> new TimeSlot(null, start));
        assertThrows(NullPointerException.class,
                () -> new TimeSlot(start, null));
    }

    @Test
    void rejectsZeroLengthAndReversedSlots() {
        assertThrows(IllegalArgumentException.class,
                () -> new TimeSlot(start, start));
        assertThrows(IllegalArgumentException.class,
                () -> new TimeSlot(start.plusHours(1), start));
    }

    @Test
    void returnsEndpointsAndDuration() {
        TimeSlot slot = new TimeSlot(start, start.plusMinutes(90));

        assertEquals(start, slot.getStart());
        assertEquals(start.plusMinutes(90), slot.getEnd());
        assertEquals(Duration.ofMinutes(90), slot.getDuration());
    }

    @Test
    void detectsOverlappingSlots() {
        TimeSlot slot = new TimeSlot(start, start.plusHours(2));
        TimeSlot inside = new TimeSlot(start.plusHours(1), start.plusHours(3));

        assertTrue(slot.overlaps(inside));
        assertTrue(inside.overlaps(slot));
    }

    @Test
    void adjacentSlotsDoNotOverlap() {
        TimeSlot first = new TimeSlot(start, start.plusHours(1));
        TimeSlot next = new TimeSlot(start.plusHours(1), start.plusHours(2));

        assertFalse(first.overlaps(next));
        assertFalse(next.overlaps(first));
    }

    @Test
    void equalityUsesStartAndEnd() {
        TimeSlot first = new TimeSlot(start, start.plusHours(1));
        TimeSlot same = new TimeSlot(start, start.plusHours(1));

        assertEquals(first, same);
        assertEquals(first.hashCode(), same.hashCode());
    }
}