/**
 * check if the booker booking for a room is valid.
 */
public interface EligibilityPolicy {
    EligibilityResult evaluate(
        Booking booking,
        Booker booker,
        Room room
    );
}
