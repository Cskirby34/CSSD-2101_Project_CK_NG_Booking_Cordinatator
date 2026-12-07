package com.studyroom.booking.service;
import com.studyroom.booking.policy.EligibilityResult;
import com.studyroom.booking.model.Booker;
import com.studyroom.booking.model.Booking;
import com.studyroom.booking.model.BookingStatus;
import com.studyroom.booking.model.Room;
import com.studyroom.booking.model.RoomFeatures;
import com.studyroom.booking.model.TimeSlot;
import com.studyroom.booking.policy.EligibilityPolicy;
import com.studyroom.booking.repository.BookingRepository;

import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class BookingService{

    private final BookingRepository repository;
    private final AvailabilityService availabilityService;
    private final EligibilityPolicy eligibilityPolicy;

    public BookingService(BookingRepository repository, AvailabilityService availabilityService, EligibilityPolicy eligibilityPolicy) {
        this.repository = Objects.requireNonNull(repository);
        this.availabilityService = Objects.requireNonNull(availabilityService);
        this.eligibilityPolicy = Objects.requireNonNull(eligibilityPolicy);
    }

    // synchronized: the availability check and the save must happen as one step,
    // otherwise two threads can both see the room as free and both book it.
    public synchronized Booking createBooking(String bookingId, Booker booker, Room room, int groupSize, Set<RoomFeatures> requiredFeatures, TimeSlot timeSlot) {

        Objects.requireNonNull(booker);
        Objects.requireNonNull(room);
        Objects.requireNonNull(timeSlot);
        Objects.requireNonNull(requiredFeatures);
        if (!availabilityService.isRoomAvailable(room, timeSlot)
                || !room.canAccommodate(groupSize)
                || !room.hasRequiredFeatures(requiredFeatures)) {
            throw new IllegalStateException("Room is not available for this request");
        }
        List<Booking> conflicts = availabilityService.getConflictingBookings(room, timeSlot);
        if (!conflicts.isEmpty()) {
            throw new IllegalStateException("Room conflicts with existing booking: " + conflicts.get(0).getBookingId());
        }

        Booking booking = new Booking(bookingId, room, booker, timeSlot);
        EligibilityResult result = eligibilityPolicy.evaluate(booking, booker, room);
        if (!result.isEligible()) {
            throw new IllegalStateException("Booker is not eligible");
        }

        booking.confirm();
        repository.save(booking);
        return booking;
    }

    public synchronized void cancelBooking(String bookingId) {
        Objects.requireNonNull(bookingId, "Booking ID cannot be null");

        Booking booking = repository.findById(bookingId)
                .orElseThrow(() ->new IllegalArgumentException("Booking not found: " + bookingId));

        // Cancelling an already-cancelled booking is a safe no-op.
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            return;
        }

        booking.cancel();
        repository.save(booking);
    }
}