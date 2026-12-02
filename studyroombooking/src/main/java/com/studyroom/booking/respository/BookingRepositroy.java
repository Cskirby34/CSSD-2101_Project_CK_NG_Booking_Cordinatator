

import java.util.List;
import java.util.Optional;

public interface BookingRepositroy {

  void save(Booking booking);

  Optional<Booking> findById(String bookingId);

  List<Booking> findOverlappingBooking(String roomId, TimeSlot requestedSlot);
}
