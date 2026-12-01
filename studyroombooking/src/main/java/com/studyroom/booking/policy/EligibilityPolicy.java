/**
 *
 */
public interface EligibilityPolicy {
    EligibilityResult evaluate(
        Booking booking,
        Booker booker,
        Room room
    );
}
