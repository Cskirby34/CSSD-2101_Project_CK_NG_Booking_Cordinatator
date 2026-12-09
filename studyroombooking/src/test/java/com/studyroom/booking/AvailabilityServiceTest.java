package com.studyroom.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.studyroom.booking.model.Booker;
import com.studyroom.booking.model.Booking;
import com.studyroom.booking.model.Room;
import com.studyroom.booking.model.RoomFeatures;
import com.studyroom.booking.model.TimeSlot;
import com.studyroom.booking.service.AvailabilityService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AvailabilityServiceTest {

    private Room room;
    private Room otherRoom;
    private Booker booker;
    private List<Booking> bookings;
    private AvailabilityService service;

    @BeforeEach
    void setUp() {
        TimeSlot openingHours = slot(8, 20);

        room = new Room("R1", "Room 101", 6,
                Set.of(RoomFeatures.MONITOR, RoomFeatures.WHITEBOARD), openingHours);
        otherRoom = new Room("R2", "Room 102", 2, Set.of(), openingHours);
        booker = new Booker("U1", "Sam", "sam@example.com");

        bookings = new ArrayList<>();
        service = new AvailabilityService(bookings);
    }

    /** Helper: a time slot on the same day from startHour to endHour. */
    private TimeSlot slot(int startHour, int endHour) {
        return new TimeSlot(
                LocalDateTime.of(2026, 12, 3, startHour, 0),
                LocalDateTime.of(2026, 12, 3, endHour, 0));
    }

    /** Helper: adds a booking to the shared list and returns it. */
    private Booking addBooking(String id, Room r, TimeSlot t) {
        Booking booking = new Booking(id, r, booker, t);
        bookings.add(booking);
        return booking;
    }

    // ---------- isRoomAvailable ----------

    @Test
    void roomIsAvailableWhenThereAreNoBookings() {
        assertTrue(service.isRoomAvailable(room, slot(10, 11)));
    }

    @Test
    void roomIsNotAvailableWhenSameSlotIsBooked() {
        addBooking("B1", room, slot(10, 11));

        assertFalse(service.isRoomAvailable(room, slot(10, 11)));
    }

    @Test
    void roomIsNotAvailableWhenSlotPartiallyOverlapsStart() {
        addBooking("B1", room, slot(10, 12));

        assertFalse(service.isRoomAvailable(room, slot(9, 11)));
    }

    @Test
    void roomIsNotAvailableWhenSlotPartiallyOverlapsEnd() {
        addBooking("B1", room, slot(10, 12));

        assertFalse(service.isRoomAvailable(room, slot(11, 13)));
    }

    @Test
    void roomIsNotAvailableWhenRequestedSlotIsInsideExistingBooking() {
        addBooking("B1", room, slot(10, 14));

        assertFalse(service.isRoomAvailable(room, slot(11, 12)));
    }

    @Test
    void roomIsNotAvailableWhenRequestedSlotContainsExistingBooking() {
        addBooking("B1", room, slot(11, 12));

        assertFalse(service.isRoomAvailable(room, slot(10, 14)));
    }

    @Test
    void backToBackBookingsDoNotConflict() {
        addBooking("B1", room, slot(10, 11));

        assertTrue(service.isRoomAvailable(room, slot(11, 12)));
        assertTrue(service.isRoomAvailable(room, slot(9, 10)));
    }

    @Test
    void bookingForAnotherRoomDoesNotBlockThisRoom() {
        addBooking("B1", otherRoom, slot(10, 11));

        assertTrue(service.isRoomAvailable(room, slot(10, 11)));
    }

    @Test
    void roomIsNotAvailableOutsideOpeningHours() {
        assertFalse(service.isRoomAvailable(room, slot(6, 7)));    // before opening
        assertFalse(service.isRoomAvailable(room, slot(21, 22)));  // after closing
        assertFalse(service.isRoomAvailable(room, slot(19, 21)));  // runs past closing
        assertFalse(service.isRoomAvailable(room, slot(7, 9)));    // starts before opening
    }

    @Test
    void slotExactlyMatchingOpeningHoursIsAllowed() {
        assertTrue(service.isRoomAvailable(room, slot(8, 20)));
    }

    // ---------- booking status ----------

    @Test
    void pendingBookingBlocksTheRoom() {
        addBooking("B1", room, slot(10, 11)); // new bookings start as PENDING

        assertFalse(service.isRoomAvailable(room, slot(10, 11)));
    }

    @Test
    void confirmedBookingBlocksTheRoom() {
        addBooking("B1", room, slot(10, 11)).confirm();

        assertFalse(service.isRoomAvailable(room, slot(10, 11)));
    }

    @Test
    void completedBookingBlocksTheRoom() {
        Booking booking = addBooking("B1", room, slot(10, 11));
        booking.confirm();
        booking.complete();

        assertFalse(service.isRoomAvailable(room, slot(10, 11)));
    }

    @Test
    void cancelledBookingFreesTheRoom() {
        Booking booking = addBooking("B1", room, slot(10, 11));
        booking.confirm();
        booking.cancel();

        assertTrue(service.isRoomAvailable(room, slot(10, 11)));
    }

    @Test
    void bookingsAddedAfterServiceCreationAreSeen() {
        assertTrue(service.isRoomAvailable(room, slot(10, 11)));

        addBooking("B1", room, slot(10, 11));

        assertFalse(service.isRoomAvailable(room, slot(10, 11)));
    }

    // ---------- getConflictingBookings ----------

    @Test
    void getConflictingBookingsReturnsEmptyListWhenNoConflict() {
        addBooking("B1", room, slot(12, 13));

        assertTrue(service.getConflictingBookings(room, slot(10, 11)).isEmpty());
    }

    @Test
    void getConflictingBookingsReturnsOnlyOverlappingBookingsForThatRoom() {
        Booking overlapping = addBooking("B1", room, slot(10, 12));
        addBooking("B2", room, slot(14, 15));        // same room, no overlap
        addBooking("B3", otherRoom, slot(10, 12));   // overlap, different room

        List<Booking> conflicts = service.getConflictingBookings(room, slot(11, 13));

        assertEquals(1, conflicts.size());
        assertTrue(conflicts.contains(overlapping));
    }

    @Test
    void getConflictingBookingsIgnoresCancelledBookings() {
        Booking booking = addBooking("B1", room, slot(10, 11));
        booking.confirm();
        booking.cancel();

        assertTrue(service.getConflictingBookings(room, slot(10, 11)).isEmpty());
    }

    // ---------- findAvailableRooms ----------

    @Test
    void findAvailableRoomsReturnsAllMatchingRooms() {
        List<Room> result = service.findAvailableRooms(
                List.of(room, otherRoom), slot(10, 11), 2, Set.of());

        assertEquals(2, result.size());
        assertTrue(result.contains(room));
        assertTrue(result.contains(otherRoom));
    }

    @Test
    void findAvailableRoomsExcludesRoomsThatAreTooSmall() {
        List<Room> result = service.findAvailableRooms(
                List.of(room, otherRoom), slot(10, 11), 5, Set.of());

        assertEquals(List.of(room), result);
    }

    @Test
    void findAvailableRoomsExcludesRoomsMissingRequiredFeatures() {
        List<Room> result = service.findAvailableRooms(
                List.of(room, otherRoom), slot(10, 11), 1, Set.of(RoomFeatures.MONITOR));

        assertEquals(List.of(room), result);
    }

    @Test
    void findAvailableRoomsExcludesBookedRooms() {
        addBooking("B1", room, slot(10, 11));

        List<Room> result = service.findAvailableRooms(
                List.of(room, otherRoom), slot(10, 11), 1, Set.of());

        assertEquals(List.of(otherRoom), result);
    }

    @Test
    void findAvailableRoomsReturnsEmptyListWhenNothingMatches() {
        List<Room> result = service.findAvailableRooms(
                List.of(room, otherRoom), slot(10, 11), 50, Set.of());

        assertTrue(result.isEmpty());
    }

    // ---------- null handling ----------

    @Test
    void constructorRejectsNullBookingList() {
        assertThrows(NullPointerException.class, () -> new AvailabilityService(null));
    }

    @Test
    void isRoomAvailableRejectsNullArguments() {
        assertThrows(NullPointerException.class,
                () -> service.isRoomAvailable(null, slot(10, 11)));
        assertThrows(NullPointerException.class,
                () -> service.isRoomAvailable(room, null));
    }

    @Test
    void getConflictingBookingsRejectsNullArguments() {
        assertThrows(NullPointerException.class,
                () -> service.getConflictingBookings(null, slot(10, 11)));
        assertThrows(NullPointerException.class,
                () -> service.getConflictingBookings(room, null));
    }

    @Test
    void findAvailableRoomsRejectsNullArguments() {
        assertThrows(NullPointerException.class,
                () -> service.findAvailableRooms(null, slot(10, 11), 1, Set.of()));
        assertThrows(NullPointerException.class,
                () -> service.findAvailableRooms(List.of(room), null, 1, Set.of()));
        assertThrows(NullPointerException.class,
                () -> service.findAvailableRooms(List.of(room), slot(10, 11), 1, null));
    }
}