
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class InMemoryBookingRepository extend BookingRepository {

  private final Map<RoomId, NavigableSet<Booking>> bookingsByRoom = new HashMap<>();

}
