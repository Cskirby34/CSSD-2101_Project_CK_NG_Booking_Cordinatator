
import java.util.Objects;

/**
 * Represents a reservation made by a booker for a specific room
 * during a particular time slot.
 */
public final class Booking{
  private final String bookingId;
  private final Room room;
  private final Booker booker;
  private final TimeSlot timeSlot;

  private BookingStatus status;
  
  /**
  * Creates a confirmed booking.
  */
  public Booking(String bookingId, Room room, Booker booker, TimeSlot timeSlot) {
        this.bookingId = Objects.requireNonNull(bookingId, "Booking ID cannot be null");
        if (bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID cannot be blank");
        }

        this.room = Objects.requireNonNull(room, "Room cannot be null");
        this.booker = Objects.requireNonNull(booker, "Booker cannot be null");
        this.timeSlot = Objects.requireNonNull(timeSlot, "Time slot cannot be null");
        this.status = BookingStatus.CONFIRMED;
    }
  
  public String getBookingId() {
        return bookingId;
    }
    public Room getRoom() {
        return room;
    }
    public Booker getBooker() {
        return booker;
    }
    public TimeSlot getTimeSlot() {
        return timeSlot;
    }
    public BookingStatus getStatus() {
        return status;
    }
  public void confirm() {
    if (status != BookingStatus.PENDING) {
        throw new IllegalStateException("Only pending bookings can be confirmed");
      }

        status = BookingStatus.CONFIRMED;
    }

  public void cancel(){
    if (status==BookingStatus.CANCELLED){
      return;
    }
    if (status != BookingStatus.CONFRIMED){
      throw new IllegalArgumentException("Only Confrimed booking can be cancelled");
    }
    status = BookingStatus.CANCELLED;
  }
  
  public void completed(){
    
    if (status != BookingStatus.CONFRIMED){
      throw new IllegalArgumentException("Only Confrimed booking can be completed");
    }
    status = BookingStatus.COMPLETED;
  }

  @Override
  public String toString(){
    return "Booking{" +
                "bookingId='" + bookingId + '\'' +
                ", room=" + room.getName() +
                ", booker=" + booker +
                ", timeSlot=" + timeSlot +
                ", status=" + status +'}';
  }
}
