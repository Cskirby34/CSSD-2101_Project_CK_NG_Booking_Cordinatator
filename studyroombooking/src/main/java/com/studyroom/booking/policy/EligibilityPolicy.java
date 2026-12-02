/**
 * check if the booker booking for a room is valid.
 *
 * @param booking the booking being evaluated
 * @param booker the person making the booking
 * @param room the room being requested
 * @return the result of the eligibility evaluation
 */
public interface EligibilityPolicy {
    EligibilityResult evaluate(Booking booking, Booker booker, Room room);
}
