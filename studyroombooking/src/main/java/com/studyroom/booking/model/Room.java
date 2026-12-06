package com.studyroom.booking.model;

import java.time.LocalTime;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public final class Room {
  private final String roomId;
  private final String name;
  private final int capacity;
  private final Set<RoomFeatures> features;
  private final TimeSlot openingHours;

  public Room(String roomId, String name, int capacity, Set<RoomFeatures> features, TimeSlot openingHours){
    this.roomId = Objects.requireNonNull(roomId, "Room id can not be null").strip();
    this.name = Objects.requireNonNull(name, "name can not be null").strip();

    if (this.roomId.isBlank() || this.name.isBlank()){
      throw new IllegalArgumentException("Room id or name must no be blank.");
    }
    if (capacity<=0) throw new IllegalArgumentException("Capacity must be greater then zero");
    this.capacity=capacity;

    this.features = features.isEmpty() ? Set.of() : Collections.unmodifiableSet(EnumSet.copyOf(features));
    this.openingHours = Objects.requireNonNull(openingHours, "Opening hours cannot be null");
  }

  public String getRoomId() { return roomId; }
  public String getName() { return name; }
  public int getCapacity() { return capacity; }
  public Set<RoomFeatures> getFeatures() { return features; }
  public TimeSlot getOpeningHours() { return openingHours; }

  /**
   * Checks whether the room can accommodate a group.
   */
  public boolean canAccommodate(int groupSize) {
    return groupSize > 0 && groupSize <= capacity;
  }

  /**
   * Checks whether the requested room has the necessary features.
   */
  public boolean hasRequiredFeatures(Set<RoomFeatures> requiredFeatures){
    Objects.requireNonNull(requiredFeatures, "Required features cannot be null");
    return features.containsAll(requiredFeatures);
  }

  /**
   * Return any requested features that this room lacks
   * @param requiredFeatures list of features the room is required
   * @throws NullPointerException if the given Set is Null
   */
  public Set<RoomFeatures> getMissingFeatures(Set<RoomFeatures> requiredFeatures){
    Objects.requireNonNull(requiredFeatures, "Required features cannot be null");
    if (requiredFeatures.isEmpty()){
      return Set.of();
    }
    EnumSet<RoomFeatures> missing = EnumSet.copyOf(requiredFeatures);
    missing.removeAll(this.features);
    return Collections.unmodifiableSet(missing);
  }

  /**
   * Checks whether the requested time slot falls within the room's daily operating hours
   * on a single calendar day.
   */
  public boolean isOpenDuring(TimeSlot requestedTime) {
      Objects.requireNonNull(requestedTime, "Requested time cannot be null");
      if (!requestedTime.getStart().toLocalDate().equals(requestedTime.getEnd().toLocalDate())) {
          return false;
      }
      LocalTime reqStart = requestedTime.getStart().toLocalTime();
      LocalTime reqEnd = requestedTime.getEnd().toLocalTime();
      LocalTime open = openingHours.getStart().toLocalTime();
      LocalTime close = openingHours.getEnd().toLocalTime();
      return !reqStart.isBefore(open) && !reqEnd.isAfter(close);
  }
  @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Room other)) {
            return false;
        }
        return roomId.equals(other.roomId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roomId);
    }

    @Override
    public String toString() {
        return "Room{" + "roomId='" + roomId + '\'' + ", name='" + name + '\'' + ", capacity=" + capacity + '}';
    }

}
