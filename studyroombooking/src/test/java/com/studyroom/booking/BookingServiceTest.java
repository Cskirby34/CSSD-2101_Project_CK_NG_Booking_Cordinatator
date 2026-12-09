package com.studyroom.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.studyroom.booking.model.Booker;
import com.studyroom.booking.model.Booking;
import com.studyroom.booking.model.BookingStatus;
import com.studyroom.booking.model.Room;
import com.studyroom.booking.model.RoomFeatures;
import com.studyroom.booking.model.TimeSlot;
import com.studyroom.booking.policy.ActiveBookingLimitPolicy;
import com.studyroom.booking.policy.EligibilityPolicy;
import com.studyroom.booking.policy.EligibilityResult;
import com.studyroom.booking.repository.BookingRepository;
import com.studyroom.booking.repository.InMemoryBookingRepository;
import com.studyroom.booking.service.AvailabilityService;
import com.studyroom.booking.service.BookingService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BookingServiceTest {

    private Room room;
    private Booker booker;
    private BookingRepository repository;
    private List<Booking> availabilityBookings;
    private AvailabilityService availabilityService;
    private EligibilityPolicy alwaysApprove;
    private BookingService service;

    @BeforeEach
    void setUp() {
        room = new Room("R1", "Room 101", 6,
                Set.of(RoomFeatures.MONITOR, RoomFeatures.WHITEBOARD), slot(8, 20));
        booker = new Booker("U1", "Sam", "sam@example.com");

        repository = new InMemoryBookingRepository();
        availabilityBookings = new ArrayList<>();
        availabilityService = new AvailabilityService(availabilityBookings);
        alwaysApprove = (booking, who, where) -> EligibilityResult.approved();

        service = new BookingService(repository, availabilityService, alwaysApprove);
    }

    /** Helper: a time slot on the same day from startHour to endHour. */
    private TimeSlot slot(int startHour, int endHour) {
        return new TimeSlot(
                LocalDateTime.of(2026, 12, 3, startHour, 0),
                LocalDateTime.of(2026, 12, 3, endHour, 0));
    }

    /** Helper: a normal valid booking request. */
    private Booking createValidBooking(String id) {
        return service.createBooking(id, booker, room, 4, Set.of(), slot(10, 11));
    }

    // ---------- createBooking: success ----------

    @Test
    void createBookingReturnsABookingWithTheRequestedDetails() {
        TimeSlot requested = slot(10, 11);

        Booking booking = service.createBooking("B1", booker, room, 4, Set.of(), requested);

        assertNotNull(booking);
        assertEquals("B1", booking.getBookingId());
        assertSame(room, booking.getRoom());
        assertSame(booker, booking.getBooker());
        assertEquals(requested, booking.getTimeSlot());
    }

    @Test
    void createBookingReturnsAConfirmedBooking() {
        Booking booking = createValidBooking("B1");

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
    }

    @Test
    void createBookingSavesTheBookingInTheRepository() {
        createValidBooking("B1");

        assertTrue(repository.findById("B1").isPresent());
    }

    @Test
    void createBookingAllowsRoomThatHasTheRequiredFeatures() {
        Booking booking = service.createBooking(
                "B1", booker, room, 4, Set.of(RoomFeatures.MONITOR), slot(10, 11));

        assertNotNull(booking);
    }

    @Test
    void createBookingAllowsGroupExactlyAtCapacity() {
        Booking booking = service.createBooking("B1", booker, room, 6, Set.of(), slot(10, 11));

        assertNotNull(booking);
    }

    // ---------- createBooking: rejected requests ----------

    @Test
    void createBookingRejectsRoomThatIsAlreadyBooked() {
        availabilityBookings.add(new Booking("EXISTING", room, booker, slot(10, 11)));

        assertThrows(IllegalStateException.class, () -> createValidBooking("B1"));
    }

    @Test
    void createBookingRejectsOverlappingTimeSlot() {
        availabilityBookings.add(new Booking("EXISTING", room, booker, slot(10, 12)));

        assertThrows(IllegalStateException.class,
                () -> service.createBooking("B1", booker, room, 4, Set.of(), slot(11, 13)));
    }

    @Test
    void createBookingRejectsSlotOutsideOpeningHours() {
        assertThrows(IllegalStateException.class,
                () -> service.createBooking("B1", booker, room, 4, Set.of(), slot(6, 7)));
        assertThrows(IllegalStateException.class,
                () -> service.createBooking("B2", booker, room, 4, Set.of(), slot(19, 21)));
    }

    @Test
    void createBookingRejectsGroupLargerThanCapacity() {
        assertThrows(IllegalStateException.class,
                () -> service.createBooking("B1", booker, room, 7, Set.of(), slot(10, 11)));
    }

    @Test
    void createBookingRejectsZeroOrNegativeGroupSize() {
        assertThrows(IllegalStateException.class,
                () -> service.createBooking("B1", booker, room, 0, Set.of(), slot(10, 11)));
        assertThrows(IllegalStateException.class,
                () -> service.createBooking("B2", booker, room, -1, Set.of(), slot(10, 11)));
    }

    @Test
    void createBookingRejectsRoomMissingRequiredFeatures() {
        assertThrows(IllegalStateException.class,
                () -> service.createBooking("B1", booker, room, 4,
                        Set.of(RoomFeatures.VIDEO_CONFERENCING), slot(10, 11)));
    }

    @Test
    void rejectedRequestIsNotSaved() {
        assertThrows(IllegalStateException.class,
                () -> service.createBooking("B1", booker, room, 99, Set.of(), slot(10, 11)));

        assertFalse(repository.findById("B1").isPresent());
    }

    // ---------- createBooking: eligibility ----------

    @Test
    void createBookingRejectsIneligibleBooker() {
        EligibilityPolicy alwaysReject =
                (booking, who, where) -> EligibilityResult.rejected("Not allowed");
        BookingService strictService =
                new BookingService(repository, availabilityService, alwaysReject);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> strictService.createBooking("B1", booker, room, 4, Set.of(), slot(10, 11)));

        assertTrue(error.getMessage().contains("not eligible"));
    }

    @Test
    void ineligibleBookingIsNotSaved() {
        EligibilityPolicy alwaysReject =
                (booking, who, where) -> EligibilityResult.rejected("Not allowed");
        BookingService strictService =
                new BookingService(repository, availabilityService, alwaysReject);

        assertThrows(IllegalStateException.class,
                () -> strictService.createBooking("B1", booker, room, 4, Set.of(), slot(10, 11)));

        assertFalse(repository.findById("B1").isPresent());
    }

    @Test
    void createBookingWorksWithTheActiveBookingLimitPolicy() {
        EligibilityPolicy limitOfOne = new ActiveBookingLimitPolicy(repository, 1);
        BookingService limitedService =
                new BookingService(repository, availabilityService, limitOfOne);

        // new bookings are confirmed automatically, so this one counts toward the limit
        limitedService.createBooking("B1", booker, room, 4, Set.of(), slot(10, 11));

        assertThrows(IllegalStateException.class,
                () -> limitedService.createBooking(
                        "B2", booker, room, 4, Set.of(), slot(12, 13)));
    }

    // ---------- createBooking: null handling ----------

    @Test
    void createBookingRejectsNullArguments() {
        assertThrows(NullPointerException.class,
                () -> service.createBooking("B1", null, room, 4, Set.of(), slot(10, 11)));
        assertThrows(NullPointerException.class,
                () -> service.createBooking("B1", booker, null, 4, Set.of(), slot(10, 11)));
        assertThrows(NullPointerException.class,
                () -> service.createBooking("B1", booker, room, 4, null, slot(10, 11)));
        assertThrows(NullPointerException.class,
                () -> service.createBooking("B1", booker, room, 4, Set.of(), null));
    }

    // ---------- cancelBooking ----------

    @Test
    void cancelBookingMarksTheBookingAsCancelled() {
        createValidBooking("B1");

        service.cancelBooking("B1");

        assertEquals(BookingStatus.CANCELLED, repository.findById("B1").get().getStatus());
    }

    @Test
    void cancelBookingRejectsUnknownBookingId() {
        assertThrows(IllegalArgumentException.class, () -> service.cancelBooking("MISSING"));
    }

    @Test
    void cancelBookingRejectsNullId() {
        assertThrows(NullPointerException.class, () -> service.cancelBooking(null));
    }

    // ---------- constructor ----------

    @Test
    void constructorRejectsNullDependencies() {
        assertThrows(NullPointerException.class,
                () -> new BookingService(null, availabilityService, alwaysApprove));
        assertThrows(NullPointerException.class,
                () -> new BookingService(repository, null, alwaysApprove));
        assertThrows(NullPointerException.class,
                () -> new BookingService(repository, availabilityService, null));
    }

    // ---------- extra cases for the behaviour table ----------

    @Test
    void createBookingAllowsBackToBackBookings() {
        availabilityBookings.add(new Booking("EXISTING", room, booker, slot(10, 11)));

        Booking booking = service.createBooking("B1", booker, room, 4, Set.of(), slot(11, 12));

        assertNotNull(booking);
    }

    @Test
    void createBookingAllowsSlotExactlyMatchingOpeningHours() {
        Booking booking = service.createBooking("B1", booker, room, 4, Set.of(), slot(8, 20));

        assertNotNull(booking);
    }

    @Test
    void groupOverCapacityByOneIsRejectedAndNothingIsSaved() {
        assertThrows(IllegalStateException.class,
                () -> service.createBooking("B1", booker, room, 7, Set.of(), slot(10, 11)));

        assertFalse(repository.findById("B1").isPresent());
    }

    @Test
    void conflictingRequestIsRejectedAndNothingIsSaved() {
        availabilityBookings.add(new Booking("EXISTING", room, booker, slot(10, 11)));

        assertThrows(IllegalStateException.class, () -> createValidBooking("B1"));

        assertFalse(repository.findById("B1").isPresent());
    }

    @Test
    void cancellingTwiceDoesNothingTheSecondTime() {
        createValidBooking("B1");

        service.cancelBooking("B1");
        service.cancelBooking("B1");

        assertEquals(BookingStatus.CANCELLED, repository.findById("B1").get().getStatus());
    }
}