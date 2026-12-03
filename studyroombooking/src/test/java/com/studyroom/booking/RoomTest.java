package com.studyroom.booking;

import static org.junit.jupiter.api.Assertions.*;

import com.studyroom.booking.model.Room;
import com.studyroom.booking.model.TimeSlot;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RoomTest {
    private final LocalDateTime start =
            LocalDateTime.of(2026, 5, 1, 9, 0);

    private Room createRoom(Set<String> features) {
        return new Room(
                "  R101  ",
                "  Quiet Study Room  ",
                4,
                features,
                new TimeSlot(start, start.plusHours(8)));
    }

    @Test
    void trimsRoomIdAndName() {
        Room room = createRoom(Set.of("whiteboard"));

        assertEquals("R101", room.getRoomId());
        assertEquals("Quiet Study Room", room.getName());
    }

    @Test
    void rejectsBlankIdAndName() {
        TimeSlot hours = new TimeSlot(start, start.plusHours(8));

        assertThrows(IllegalArgumentException.class,
                () -> new Room("  ", "Room", 4, Set.of(), hours));
        assertThrows(IllegalArgumentException.class,
                () -> new Room("R101", "  ", 4, Set.of(), hours));
    }

    @Test
    void rejectsNonPositiveCapacity() {
        TimeSlot hours = new TimeSlot(start, start.plusHours(8));

        assertThrows(IllegalArgumentException.class,
                () -> new Room("R101", "Room", 0, Set.of(), hours));
    }

    @Test
    void canAccommodateOnlyPositiveGroupsWithinCapacity() {
        Room room = createRoom(Set.of());

        assertFalse(room.canAccommodate(0));
        assertFalse(room.canAccommodate(-1));
        assertTrue(room.canAccommodate(1));
        assertTrue(room.canAccommodate(4));
        assertFalse(room.canAccommodate(5));
    }

    @Test
    void checksRequiredFeatures() {
        Room room = createRoom(Set.of("whiteboard", "projector"));

        assertTrue(room.hasRequiredFeatures(Set.of("whiteboard")));
        assertTrue(room.hasRequiredFeatures(Set.of()));
        assertFalse(room.hasRequiredFeatures(Set.of("whiteboard", "computer")));
    }

    @Test
    void copiedFeaturesCannotBeChangedThroughOriginalSet() {
        Set<String> features = new HashSet<>(Set.of("whiteboard"));
        Room room = createRoom(features);

        features.add("projector");

        assertEquals(Set.of("whiteboard"), room.getFeatures());
        assertThrows(UnsupportedOperationException.class,
                () -> room.getFeatures().add("projector"));
    }

    @Test
    void checksEntireRequestedSlotAgainstOpeningHours() {
        Room room = createRoom(Set.of());

        assertTrue(room.isOpenDuring(
                new TimeSlot(start, start.plusHours(1))));
        assertTrue(room.isOpenDuring(
                new TimeSlot(start.plusHours(1), start.plusHours(8))));
        assertFalse(room.isOpenDuring(
                new TimeSlot(start.minusMinutes(1), start.plusHours(1))));
        assertFalse(room.isOpenDuring(
                new TimeSlot(start.plusHours(7), start.plusHours(9))));
    }
}