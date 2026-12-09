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

/**
 * Transactional application service coordinating reservation creation, validation,
 * policy enforcement, confirmation, and idempotent cancellation.
 */
public final class BookingService{

    private final BookingRepository repository;
    private final AvailabilityService availabilityService;
    private final EligibilityPolicy eligibilityPolicy;
    
    /**
     * Constructs a {@code BookingService} with injected collaborators.
     *
     * @param repository          persistence abstraction for storing bookings
     * @param availabilityService query service for conflict and opening-hour checks
     * @param eligibilityPolicy   pluggable strategy for user booking rules
     * @throws NullPointerException if any dependency is null
     */
    public BookingService(BookingRepository repository, AvailabilityService availabilityService, EligibilityPolicy eligibilityPolicy) {
        this.repository = Objects.requireNonNull(repository);
        this.availabilityService = Objects.requireNonNull(availabilityService);
        this.eligibilityPolicy = Objects.requireNonNull(eligibilityPolicy);
    }

    // synchronized: the availability check and the save must happen as one step,
    // otherwise two threads can both see the room as free and both book it.
    /**
     * Validates, evaluates policy rules, confirms, and persists a new booking.
     *
     * @param bookingId        unique reservation identifier
     * @param booker           user making the reservation
     * @param room             target study room
     * @param groupSize        number of attendees
     * @param requiredFeatures required equipment/accessibility features
     * @param timeSlot         requested time interval
     * @return the newly confirmed {@link Booking}
     * @throws NullPointerException     if any argument is null
     * @throws IllegalArgumentException if {@code bookingId} is blank
     * @throws IllegalStateException    if room constraints, schedule availability, or policy rules fail
     */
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

    /**
     * Cancels an existing confirmed booking and persists the updated status.
     *
     * @param bookingId unique identifier of the booking to cancel
     * @throws NullPointerException     if {@code bookingId} is null
     * @throws IllegalArgumentException if no booking exists with {@code bookingId}
     * @throws IllegalStateException    if the booking cannot transition to {@code CANCELLED}
     */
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
