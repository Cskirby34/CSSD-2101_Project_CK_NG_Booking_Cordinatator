package com.studyroom.booking;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.studyroom.booking.model.Booker;
import com.studyroom.booking.model.Booking;
import com.studyroom.booking.model.Room;
import com.studyroom.booking.model.RoomFeatures;
import com.studyroom.booking.model.TimeSlot;
import com.studyroom.booking.policy.ActiveBookingLimitPolicy;
import com.studyroom.booking.policy.EligibilityResult;
import com.studyroom.booking.repository.BookingRepository;
import com.studyroom.booking.repository.InMemoryBookingRepository;

import java.time.LocalDateTime;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EligibilityPolicyTest {

    private static final int LIMIT = 2;

    private Room room;
    private Booker booker;
    private Booker otherBooker;
    private BookingRepository repository;
    private ActiveBookingLimitPolicy policy;

    @BeforeEach
    void setUp() {
        room = new Room("R1", "Room 101", 6,
                Set.of(RoomFeatures.WHITEBOARD), slot(8, 20));
        booker = new Booker("U1", "Sam", "sam@example.com");
        otherBooker = new Booker("U2", "Alex", "alex@example.com");

        repository = new InMemoryBookingRepository();
        policy = new ActiveBookingLimitPolicy(repository, LIMIT);
    }

    /** Helper: a time slot on the same day from startHour to endHour. */
    private TimeSlot slot(int startHour, int endHour) {
        return new TimeSlot(
                LocalDateTime.of(2026, 12, 3, startHour, 0),
                LocalDateTime.of(2026, 12, 3, endHour, 0));
    }

    /** Helper: saves a CONFIRMED booking for the given booker. */
    private Booking saveConfirmedBooking(String id, Booker who, int startHour) {
        Booking booking = new Booking(id, room, who, slot(startHour, startHour + 1));
        booking.confirm();
        repository.save(booking);
        return booking;
    }

    /** Helper: the booking being requested right now (not yet saved). */
    private Booking newRequest() {
        return new Booking("NEW", room, booker, slot(18, 19));
    }

    // ---------- under / at / over the limit ----------

    @Test
    void approvesBookerWithNoExistingBookings() {
        EligibilityResult result = policy.evaluate(newRequest(), booker, room);

        assertTrue(result.isEligible());
    }

    @Test
    void approvesBookerUnderTheLimit() {
        saveConfirmedBooking("B1", booker, 9);

        EligibilityResult result = policy.evaluate(newRequest(), booker, room);

        assertTrue(result.isEligible());
    }

    @Test
    void rejectsBookerAtTheLimit() {
        saveConfirmedBooking("B1", booker, 9);
        saveConfirmedBooking("B2", booker, 11);

        EligibilityResult result = policy.evaluate(newRequest(), booker, room);

        assertFalse(result.isEligible());
    }

    @Test
    void rejectsBookerOverTheLimit() {
        saveConfirmedBooking("B1", booker, 9);
        saveConfirmedBooking("B2", booker, 11);
        saveConfirmedBooking("B3", booker, 13);

        EligibilityResult result = policy.evaluate(newRequest(), booker, room);

        assertFalse(result.isEligible());
    }

    @Test
    void limitOfOneRejectsAfterFirstBooking() {
        ActiveBookingLimitPolicy strictPolicy = new ActiveBookingLimitPolicy(repository, 1);
        saveConfirmedBooking("B1", booker, 9);

        assertFalse(strictPolicy.evaluate(newRequest(), booker, room).isEligible());
    }

    // ---------- result details ----------

    @Test
    void approvedResultHasNoReason() {
        EligibilityResult result = policy.evaluate(newRequest(), booker, room);

        assertTrue(result.getReason().isEmpty());
    }

    @Test
    void rejectedResultNamesTheBookerAndTheLimit() {
        saveConfirmedBooking("B1", booker, 9);
        saveConfirmedBooking("B2", booker, 11);

        EligibilityResult result = policy.evaluate(newRequest(), booker, room);

        assertTrue(result.getReason().contains("Sam"));
        assertTrue(result.getReason().contains(String.valueOf(LIMIT)));
    }

    // ---------- which bookings count ----------

    @Test
    void cancelledBookingsDoNotCountTowardTheLimit() {
        Booking cancelled = saveConfirmedBooking("B1", booker, 9);
        cancelled.cancel();
        repository.save(cancelled);
        saveConfirmedBooking("B2", booker, 11);

        assertTrue(policy.evaluate(newRequest(), booker, room).isEligible());
    }

    @Test
    void otherBookersBookingsDoNotCountTowardTheLimit() {
        saveConfirmedBooking("B1", otherBooker, 9);
        saveConfirmedBooking("B2", otherBooker, 11);
        saveConfirmedBooking("B3", otherBooker, 13);

        assertTrue(policy.evaluate(newRequest(), booker, room).isEligible());
    }

    @Test
    void bookingsSavedAfterPolicyCreationAreSeen() {
        assertTrue(policy.evaluate(newRequest(), booker, room).isEligible());

        saveConfirmedBooking("B1", booker, 9);
        saveConfirmedBooking("B2", booker, 11);

        assertFalse(policy.evaluate(newRequest(), booker, room).isEligible());
    }

    @Test
    void cancellingABookingFreesUpASlotUnderTheLimit() {
        saveConfirmedBooking("B1", booker, 9);
        Booking second = saveConfirmedBooking("B2", booker, 11);
        assertFalse(policy.evaluate(newRequest(), booker, room).isEligible());

        second.cancel();
        repository.save(second);

        assertTrue(policy.evaluate(newRequest(), booker, room).isEligible());
    }

    // ---------- validation ----------

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(NullPointerException.class,
                () -> new ActiveBookingLimitPolicy(null, LIMIT));
    }

    @Test
    void constructorRejectsNonPositiveLimit() {
        assertThrows(IllegalArgumentException.class,
                () -> new ActiveBookingLimitPolicy(repository, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new ActiveBookingLimitPolicy(repository, -1));
    }

    @Test
    void evaluateRejectsNullArguments() {
        Booking request = newRequest();

        assertThrows(NullPointerException.class,
                () -> policy.evaluate(null, booker, room));
        assertThrows(NullPointerException.class,
                () -> policy.evaluate(request, null, room));
        assertThrows(NullPointerException.class,
                () -> policy.evaluate(request, booker, null));
    }
}

