package com.studyroom.booking.model;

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
   * Checks if the booking falls during the room's opening hours.
   */
  public boolean isOpenDuring(TimeSlot requestedTime){
    Objects.requireNonNull(requestedTime, "Requested time cannot be null");
    return !requestedTime.getStart().isBefore(openingHours.getStart()) && !requestedTime.getEnd().isAfter(openingHours.getEnd());
  }

}