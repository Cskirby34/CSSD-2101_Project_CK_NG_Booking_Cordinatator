import java.util.Objects;
import java.util.Set;

public final class Room {
  private final String roomId;
  private final String name;
  private final int capacity;
  private final Set<String> features;
  private final TimeSlot openingHours;

    public Room(String roomId, String name, int capacity, Set<String> features, TimeSlot OpeningHours){
      this.roomId = Objects.requireNonNull(roomId, "Room id can not be null").strip();
      this.name = Objects.requireNonNull(name, "name can not be null").strip();

      if (this.roomId.isBlank() || this.name.isBlank()){
        throw new IllegalArgumentException("Room id or name must no be blank.");
      }
      if (capacity<=0) throw new IllegalArgumentException("Capacity must be greater then zero");
      this.capacity=capacity;
      
      this.features = Set.copyOf(Objects.requireNonNull(features, "Features cannot be null"));
      this.openingHours = Objects.requireNonNull(openingHours, "Opening hours cannot be null");
    }

    public String getRoomId() { return roomId; }
    public String getName() { return name; }
    public int getCapacity() { return capacity; }
    public Set<String> getFeatures() { return features; }
    public TimeSlot getOpeningHours() { return openingHours; }

    /**
     * Checks whether the room can accommodate a group.
     */
    public boolean canAccommodate(int groupSize) {
        return groupSize > 0 && groupSize <= capacity;
    }
  
    /**
     * Checks weather the request room has the nessary features
     */
    public boolean hasRequiredFeatures(Set<String> requiredFeatures){
         Objects.requireNonNull(requiredFeatures, "Required features cannot be null");
         return features.containsAll(requiredFeatures);
    }
  
    /**
     *checks if you booking during it avilable time
     *
     */
    public boolean isOpenDuring(TimeSlot requestedTime){
         Objects.requireNonNull(requestedTime, "Requested time cannot be null");
         return !requestedTime.getStart().isBefore(openingHours.getStart()) && !requestedTime.getEnd().isAfter(openingHours.getEnd());
    }
  
}
