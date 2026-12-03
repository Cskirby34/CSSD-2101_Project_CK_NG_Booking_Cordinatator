package com.studyroom.booking.service;

import com.studyroom.booking.model.Booking;
import com.studyroom.booking.model.BookingStatus;
import com.studyroom.booking.model.Room;
import com.studyroom.booking.model.RoomFeatures;
import com.studyroom.booking.model.TimeSlot;
import com.studyroom.booking.repository.BookingRepository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Checks room availability against the existing bookings.
 *
 * A room is available for a requested time slot when:
 * 1. the slot falls inside the room's opening hours, and
 * 2. no active booking for that room overlaps the slot.
 *
 * Cancelled and rejected bookings do not block a room.
 */
public final class AvailabilityService {

    private final List<Booking> bookings;

    /**
     * Creates a service that checks against the given bookings.
     * The list is not copied, so bookings added to it later
     * are seen by this service.
     *
     * @param bookings the list of all bookings
     * @throws NullPointerException if bookings is null
     */
    public AvailabilityService(List<Booking> bookings) {
        this.bookings = Objects.requireNonNull(bookings, "Bookings cannot be null");
    }

    /**
     * Checks whether a room is free for the requested time slot.
     *
     * @param room the room to check
     * @param requestedTime the time slot wanted
     * @return true if the room is open and has no conflicting booking
     * @throws NullPointerException if an argument is null
     */
    public boolean isRoomAvailable(Room room, TimeSlot requestedTime) {
        Objects.requireNonNull(room, "Room cannot be null");
        Objects.requireNonNull(requestedTime, "Requested time cannot be null");

        if (!room.isOpenDuring(requestedTime)) {
            return false;
        }
        return getConflictingBookings(room, requestedTime).isEmpty();
    }

    /**
     * Returns the active bookings for a room that overlap the requested time.
     *
     * @param room the room to check
     * @param requestedTime the time slot wanted
     * @return a list of conflicting bookings (empty if none)
     * @throws NullPointerException if an argument is null
     */
    public List<Booking> getConflictingBookings(Room room, TimeSlot requestedTime) {
        Objects.requireNonNull(room, "Room cannot be null");
        Objects.requireNonNull(requestedTime, "Requested time cannot be null");

        List<Booking> conflicts = new ArrayList<>();
        for (Booking booking : bookings) {
            if (booking.getRoom().getRoomId().equals(room.getRoomId())
                    && blocksRoom(booking)
                    && booking.getTimeSlot().overlaps(requestedTime)) {
                conflicts.add(booking);
            }
        }
        return conflicts;
    }

    /**
     * Finds all rooms that can host a group during the requested time.
     *
     * @param rooms the rooms to search
     * @param requestedTime the time slot wanted
     * @param groupSize number of people
     * @param requiredFeatures features the room must have (may be empty)
     * @return a list of matching rooms (empty if none)
     * @throws NullPointerException if an argument is null
     */
    public List<Room> findAvailableRooms(Collection<Room> rooms,
                                         TimeSlot requestedTime,
                                         int groupSize,
                                         Set<RoomFeatures> requiredFeatures) {
        Objects.requireNonNull(rooms, "Rooms cannot be null");
        Objects.requireNonNull(requestedTime, "Requested time cannot be null");
        Objects.requireNonNull(requiredFeatures, "Required features cannot be null");

        List<Room> available = new ArrayList<>();
        for (Room room : rooms) {
            if (room.canAccommodate(groupSize)
                    && room.hasRequiredFeatures(requiredFeatures)
                    && isRoomAvailable(room, requestedTime)) {
                available.add(room);
            }
        }
        return available;
    }

    /**
     * Only bookings that are still active hold a room.
     * Cancelled and rejected bookings free the time slot.
     */
    private boolean blocksRoom(Booking booking) {
        BookingStatus status = booking.getStatus();
        return status != BookingStatus.CANCELLED && status != BookingStatus.REJECTED;
    }
}
