package com.studyroom.booking.policy;

import com.studyroom.booking.model.Booker;
import com.studyroom.booking.model.Booking;
import com.studyroom.booking.model.Room;
import com.studyroom.booking.repository.BookingRepository;

import java.util.List;
import java.util.Objects;

/**
 * Strategy implementation that limits the number of concurrent active (CONFIRMED)
 * bookings a single booker may hold.
 */
public final class ActiveBookingLimitPolicy implements EligibilityPolicy {

    private final BookingRepository repository;
    private final int maxActiveBookings;
    
    /**
     * Constructs an active-booking quota policy.
     *
     * @param repository        repository queried for existing confirmed reservations
     * @param maxActiveBookings maximum concurrent active bookings allowed per user (must be {@code >= 1})
     * @throws NullPointerException     if {@code repository} is null
     * @throws IllegalArgumentException if {@code maxActiveBookings <= 0}
     */
    public ActiveBookingLimitPolicy(BookingRepository repository, int maxActiveBookings) {
        this.repository = Objects.requireNonNull(repository, "Repository cannot be null");
        if (maxActiveBookings <= 0) {
            throw new IllegalArgumentException("Max active bookings must be greater than zero");
        }
        this.maxActiveBookings = maxActiveBookings;
    }

    @Override
    public EligibilityResult evaluate(Booking booking, Booker booker, Room room) {
        Objects.requireNonNull(booking, "Booking cannot be null");
        Objects.requireNonNull(booker, "Booker cannot be null");
        Objects.requireNonNull(room, "Room cannot be null");

        List<Booking> activeBookings = repository.findActiveBookingsByBooker(booker.getBookerId());
        if (activeBookings.size() >= maxActiveBookings) {
            return EligibilityResult.rejected(
                "Booker " + booker.getName() + " has reached the limit of "
                + maxActiveBookings + " active bookings"
            );
        }
        return EligibilityResult.approved();
    }
}
