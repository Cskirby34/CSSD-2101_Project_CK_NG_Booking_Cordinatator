package com.studyroom.booking.model;

import java.time.LocalTime;
import java.util.*;

/**
 * Immutable domain entity representing a physical study room.
 *
 * <p>Acts as the GRASP <i>Information Expert</i> for room-level constraints,
 * evaluating group capacity, required equipment, and daily operating hours.
 * Features are defensively copied into an unmodifiable {@link EnumSet}.</p>
 */
public final class Room {
  private final String roomId;
  private final String name;
  private final int capacity;
  private final Set<RoomFeatures> features;
  private final TimeSlot openingHours;

  /**
   * Constructs a validated {@code Room}.
   *
   * @param roomId       unique room identifier
   * @param name         human-readable room name
   * @param capacity     maximum occupancy (must be strictly positive)
   * @param features     set of available {@link RoomFeatures} (may be empty, must not be null)
   * @param openingHours daily operating window represented by its start and end times
   * @throws NullPointerException     if any reference parameter is null
   * @throws IllegalArgumentException if {@code roomId} or {@code name} is blank, or {@code capacity <= 0}
   */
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
   * @param groupSize number of attendees
   * @return {@code true} if {@code 1 <= groupSize <= capacity}; {@code false} otherwise
   */
  public boolean canAccommodate(int groupSize) {
    return groupSize > 0 && groupSize <= capacity;
  }

  /**
   * Checks whether this room provides all requested equipment/accessibility features.
   *
   * @param requiredFeatures set of required features (may be empty)
   * @return {@code true} if all required features are present
   * @throws NullPointerException if {@code requiredFeatures} is null
   */
  public boolean hasRequiredFeatures(Set<RoomFeatures> requiredFeatures){
    Objects.requireNonNull(requiredFeatures, "Required features cannot be null");
    return features.containsAll(requiredFeatures);
  }

  /**
   * Return any requested features that this room lacks
   *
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
   * Verifies that {@code requestedTime} starts and ends on the same calendar day
   * and falls completely within this room's daily opening and closing times.
   *
   * @param requestedTime candidate reservation interval
   * @return {@code true} if the slot is within daily operating hours
   * @throws NullPointerException if {@code requestedTime} is null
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
