package com.studyroom.booking;

import com.studyroom.booking.model.Booker;
import com.studyroom.booking.model.Booking;
import com.studyroom.booking.model.Room;
import com.studyroom.booking.model.RoomFeatures;
import com.studyroom.booking.model.TimeSlot;
import com.studyroom.booking.policy.ActiveBookingLimitPolicy;
import com.studyroom.booking.policy.EligibilityPolicy;
import com.studyroom.booking.repository.BookingRepository;
import com.studyroom.booking.repository.InMemoryBookingRepository;
import com.studyroom.booking.service.AvailabilityService;
import com.studyroom.booking.service.BookingService;

import java.time.LocalDateTime;
import java.util.*;
//laying the gorunds works for tracing
public final class Main {
    private Main() {}

    public static void main(String[] args) {
        List<Booking> activeSchedule = new ArrayList<>();
        BookingRepository repository = new InMemoryBookingRepository() {
            @Override
            public synchronized void save(Booking booking) {
                super.save(booking);
                activeSchedule.remove(booking);
                activeSchedule.add(booking);
            }
        };

        EligibilityPolicy policy = new ActiveBookingLimitPolicy(repository, 2);
        AvailabilityService availabilityService = new AvailabilityService(activeSchedule);
        BookingService bookingService = new BookingService(repository, availabilityService, policy);
        
        TimeSlot dailyHours = new TimeSlot(
                LocalDateTime.of(2026, 12, 7, 8, 0),
                LocalDateTime.of(2026, 12, 7, 22, 0)
        );
        Room roomA = new Room("R101", "Quiet Pod A", 4, Set.of(RoomFeatures.WHITEBOARD, RoomFeatures.MONITOR), dailyHours);
        Room roomB = new Room("R102", "Collab Suite B", 8, Set.of(RoomFeatures.WHITEBOARD, RoomFeatures.VIDEO_CONFERENCING), dailyHours);
        List<Room> catalog = List.of(roomA, roomB);

        Booker alice = new Booker("U001", "Alice Chen", "alice@university.ca");
        Booker bob = new Booker("U002", "Bob Patel", "bob@university.ca");

        TimeSlot morningSlot = new TimeSlot(
                LocalDateTime.of(2026, 12, 7, 10, 0),
                LocalDateTime.of(2026, 12, 7, 11, 0));
        TimeSlot adjacentSlot = new TimeSlot(
                LocalDateTime.of(2026, 12, 7, 11, 0),
                LocalDateTime.of(2026, 12, 7, 12, 0));
        TimeSlot afternoonSlot = new TimeSlot(
                LocalDateTime.of(2026, 12, 7, 14, 0),
                LocalDateTime.of(2026, 12, 7, 15, 0));

        System.out.println("=== Study-Room Booking Coordinator Demo ===");

        // Step 1: Search Available Rooms
        List<Room> matches = availabilityService.findAvailableRooms(
                catalog, morningSlot, 4, Set.of(RoomFeatures.WHITEBOARD));
        System.out.println("[1] Available rooms for 4 people w/ whiteboard: " + matches);

        // Step 2: Confirm Valid Booking
        Booking b1 = bookingService.createBooking(
                "BK-1001", alice, roomA, 3, Set.of(RoomFeatures.WHITEBOARD), morningSlot);
        System.out.println("[2] Confirmed booking: " + b1);

        // Step 3: Adjacent Boundary Succeeds ([11:00, 12:00) touches [10:00, 11:00))
        Booking b2 = bookingService.createBooking(
                "BK-1002", alice, roomA, 2, Set.of(), adjacentSlot);
        System.out.println("[3] Back-to-back adjacent booking confirmed: " + b2);

        // Step 4: Reject Overlapping Booking
        try {
            TimeSlot overlap = new TimeSlot(
                    LocalDateTime.of(2026, 12, 7, 10, 30),
                    LocalDateTime.of(2026, 12, 7, 11, 30));
            bookingService.createBooking("BK-1003", bob, roomA, 2, Set.of(), overlap);
        } catch (IllegalStateException ex) {
            System.out.println("[4] Conflict rejected as expected: " + ex.getMessage());
        }

        // Step 5: Enforce ActiveBookingLimitPolicy (Alice already has 2 active bookings)
        try {
            bookingService.createBooking("BK-1004", alice, roomB, 4, Set.of(), afternoonSlot);
        } catch (IllegalStateException ex) {
            System.out.println("[5] Policy limit rejected as expected: " + ex.getMessage());
        }

        // Step 6: Idempotent Cancellation & Slot Reuse
        bookingService.cancelBooking("BK-1001");
        bookingService.cancelBooking("BK-1001"); // Second call is a safe no-op
        System.out.println("[6] BK-1001 cancelled idempotently. Room A available at 10:00? "
                + availabilityService.isRoomAvailable(roomA, morningSlot));

        Booking b5 = bookingService.createBooking("BK-1005", bob, roomA, 2, Set.of(), morningSlot);
        System.out.println("[7] Re-booked freed slot for Bob: " + b5);
    }
}
