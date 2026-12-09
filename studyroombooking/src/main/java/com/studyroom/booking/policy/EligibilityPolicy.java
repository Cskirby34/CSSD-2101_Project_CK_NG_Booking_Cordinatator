package com.studyroom.booking.policy;

import com.studyroom.booking.model.Booker;
import com.studyroom.booking.model.Booking;
import com.studyroom.booking.model.Room;

/**
 * Checks if the booker booking for a room is valid.
 */
@FunctionalInterface
public interface EligibilityPolicy {
    /**
     * Evaluates whether the candidate booking complies with policy rules.
     *
     * @param booking the booking being evaluated
     * @param booker the person making the booking
     * @param room the room being requested
     * @return the result of the eligibility evaluation
     */
    EligibilityResult evaluate(Booking booking, Booker booker, Room room);
}
