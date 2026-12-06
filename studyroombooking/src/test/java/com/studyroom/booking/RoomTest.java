package com.studyroom.booking;

import static org.junit.jupiter.api.Assertions.*;

import com.studyroom.booking.model.Room;
import com.studyroom.booking.model.RoomFeatures;
import com.studyroom.booking.model.TimeSlot;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RoomTest {
    private final LocalDateTime start =
            LocalDateTime.of(2026, 5, 1, 9, 0);

    private Room createRoom(Set<RoomFeatures> features) {
        return new Room(
                "  R101  ",
                "  Quiet Study Room  ",
                4,
                features,
                new TimeSlot(start, start.plusHours(8)));
    }

    @Test
    void trimsRoomIdAndName() {
        Room room = createRoom(Set.of(RoomFeatures.WHITEBOARD));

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
        Room room = createRoom(Set.of(RoomFeatures.WHITEBOARD, RoomFeatures.MONITOR));

        assertTrue(room.hasRequiredFeatures(Set.of(RoomFeatures.WHITEBOARD)));
        assertTrue(room.hasRequiredFeatures(Set.of()));
        assertFalse(room.hasRequiredFeatures(
                Set.of(RoomFeatures.WHITEBOARD, RoomFeatures.VIDEO_CONFERENCING)));
    }

    @Test
    void copiedFeaturesCannotBeChangedThroughOriginalSet() {
        Set<RoomFeatures> features = new HashSet<>(Set.of(RoomFeatures.WHITEBOARD));
        Room room = createRoom(features);

        features.add(RoomFeatures.MONITOR);

        assertEquals(Set.of(RoomFeatures.WHITEBOARD), room.getFeatures());
        assertThrows(UnsupportedOperationException.class,
                () -> room.getFeatures().add(RoomFeatures.MONITOR));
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