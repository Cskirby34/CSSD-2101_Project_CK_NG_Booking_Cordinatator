package com.studyroom.booking;

import com.studyroom.booking.model.Booker;
import com.studyroom.booking.model.Booking;
import com.studyroom.booking.model.BookingStatus;
import com.studyroom.booking.model.Room;
import com.studyroom.booking.model.RoomFeatures;
import com.studyroom.booking.model.TimeSlot;
import com.studyroom.booking.policy.ActiveBookingLimitPolicy;
import com.studyroom.booking.policy.EligibilityPolicy;
import com.studyroom.booking.repository.BookingRepository;
import com.studyroom.booking.repository.InMemoryBookingRepository;
import com.studyroom.booking.service.AvailabilityService;
import com.studyroom.booking.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class BookingIntegrationTest {
    private List<Booking> sharedBookings;
    private BookingRepository repository;
    private AvailabilityService availabilityService;
    private BookingService bookingService;
    private List<Room> catalog;
    private Room smallPod;
    private Room largeSuite;
    private Booker alice;
    private Booker bob;

    @BeforeEach
    void setUp() {
        sharedBookings = new ArrayList<>();
        repository = new InMemoryBookingRepository() {
            @Override
            public synchronized void save(Booking booking) {
                super.save(booking);
                sharedBookings.remove(booking);
                sharedBookings.add(booking);
            }
        };
        EligibilityPolicy policy = new ActiveBookingLimitPolicy(repository, 2);
        availabilityService = new AvailabilityService(sharedBookings);
        bookingService = new BookingService(repository, availabilityService, policy);

        TimeSlot hours = new TimeSlot(
                LocalDateTime.of(2026, 12, 7, 8, 0),
                LocalDateTime.of(2026, 12, 7, 22, 0)
        );
        smallPod = new Room("R101", "Small Pod", 3, Set.of(RoomFeatures.WHITEBOARD), hours);
        largeSuite = new Room("R102", "Large Suite", 8, Set.of(RoomFeatures.WHITEBOARD, RoomFeatures.VIDEO_CONFERENCING), hours);
        catalog = List.of(smallPod, largeSuite);

        alice = new Booker("U001", "Alice Chen", "alice@university.ca");
        bob = new Booker("U002", "Bob Patel", "bob@university.ca");
    }

    @Test
    void fullWorkflowSearchBookConflictPolicyLimitCancelAndRebook() {
        TimeSlot morning = new TimeSlot(LocalDateTime.of(2026, 12, 7, 9, 0), LocalDateTime.of(2026, 12, 7, 10, 0));
        TimeSlot midday = new TimeSlot(LocalDateTime.of(2026, 12, 7, 10, 0), LocalDateTime.of(2026, 12, 7, 11, 0));
        TimeSlot afternoon = new TimeSlot(LocalDateTime.of(2026, 12, 7, 13, 0), LocalDateTime.of(2026, 12, 7, 14, 0));

        // 1. Search available rooms for 5 people -> only largeSuite qualifies
        List<Room> availableForFive = availabilityService.findAvailableRooms(
                catalog, morning, 5, Set.of(RoomFeatures.WHITEBOARD)
        );
        assertEquals(1, availableForFive.size());
        assertEquals("R102", availableForFive.get(0).getRoomId());

        // 2. Alice confirms 2 bookings (reaches maxActiveBookings = 2)
        Booking b1 = bookingService.createBooking("BK-1", alice, largeSuite, 5, Set.of(), morning);
        Booking b2 = bookingService.createBooking("BK-2", alice, smallPod, 2, Set.of(), midday);
        assertEquals(BookingStatus.CONFIRMED, b1.getStatus());
        assertEquals(BookingStatus.CONFIRMED, b2.getStatus());

        // 3. Bob tries to book largeSuite overlapping with morning -> rejected
        TimeSlot overlappingMorning = new TimeSlot(
                LocalDateTime.of(2026, 12, 7, 9, 30),
                LocalDateTime.of(2026, 12, 7, 10, 30)
        );
        assertThrows(IllegalStateException.class, () ->
                bookingService.createBooking("BK-CONFLICT", bob, largeSuite, 4, Set.of(), overlappingMorning)
        );

        // 4. Alice's 3rd booking is rejected by ActiveBookingLimitPolicy
        assertThrows(IllegalStateException.class, () ->
                bookingService.createBooking("BK-3", alice, smallPod, 2, Set.of(), afternoon)
        );

        // 5. Alice cancels BK-1 idempotently -> frees largeSuite AND restores her quota
        bookingService.cancelBooking("BK-1");
        bookingService.cancelBooking("BK-1"); // Second call is a safe no-op
        assertEquals(BookingStatus.CANCELLED, repository.findById("BK-1").orElseThrow().getStatus());
        assertTrue(availabilityService.isRoomAvailable(largeSuite, morning));

        // 6. Alice can now book afternoon, and Bob can book largeSuite at morning
        Booking b3 = bookingService.createBooking("BK-3", alice, smallPod, 2, Set.of(), afternoon);
        Booking b4 = bookingService.createBooking("BK-4", bob, largeSuite, 6, Set.of(RoomFeatures.VIDEO_CONFERENCING), morning);
        assertEquals(BookingStatus.CONFIRMED, b3.getStatus());
        assertEquals(BookingStatus.CONFIRMED, b4.getStatus());
    }

    @Test
    void concurrentBookingsForSameRoomAndSlotYieldExactlyOneWinner() throws Exception {
        int threadCount = 10;
        TimeSlot contestedSlot = new TimeSlot(
                LocalDateTime.of(2026, 12, 7, 16, 0),
                LocalDateTime.of(2026, 12, 7, 17, 0)
        );

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startGate = new CountDownLatch(1);

        try {
            List<Callable<Boolean>> tasks = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                final int index = i;
                Booker contender = new Booker("U-" + index, "Student " + index, "s" + index + "@university.ca");
                tasks.add(() -> {
                    readyLatch.countDown();
                    startGate.await();
                    try {
                        bookingService.createBooking(
                                "BK-CONCURRENT-" + index,
                                contender,
                                smallPod,
                                2,
                                Set.of(RoomFeatures.WHITEBOARD),
                                contestedSlot
                        );
                        return true;
                    } catch (IllegalStateException e) {
                        return false;
                    }
                });
            }

            List<Future<Boolean>> futures = new ArrayList<>();
            for (Callable<Boolean> task : tasks) {
                futures.add(executor.submit(task));
            }

            readyLatch.await();
            startGate.countDown();

            int confirmedCount = 0;
            int rejectedCount = 0;
            for (Future<Boolean> future : futures) {
                if (future.get()) {
                    confirmedCount++;
                } else {
                    rejectedCount++;
                }
            }

            assertEquals(1, confirmedCount, "Exactly one concurrent booking must succeed");
            assertEquals(threadCount - 1, rejectedCount, "All other concurrent bookings must be rejected");
            assertEquals(1, availabilityService.getConflictingBookings(smallPod, contestedSlot).size());
        } finally {
            executor.shutdownNow();
        }
    }
}
