package com.studyroom.booking.respository;

import com.studyroom.booking.model.Booking;
import com.studyroom.booking.model.TimeSlot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class InMemoryBookingRepository implements BookingRepositroy {

  private final Map<String, Booking> bookingsById = new LinkedHashMap<>();

  @Override
  public void save(Booking booking) {
    Objects.requireNonNull(booking, "Booking cannot be null");
    bookingsById.put(booking.getBookingId(), booking);
  }

  @Override
  public Optional<Booking> findById(String bookingId) {
    Objects.requireNonNull(bookingId, "Booking ID cannot be null");
    return Optional.ofNullable(bookingsById.get(bookingId.strip()));
  }

  @Override
  public List<Booking> findOverLappingBookings(String roomId, TimeSlot requestedSlot) {
    Objects.requireNonNull(roomId, "Room ID cannot be null");
    Objects.requireNonNull(requestedSlot, "Requested slot cannot be null");

    List<Booking> result = new ArrayList<>();
    for (Booking booking : bookingsById.values()) {
      if (booking.getRoom().getRoomId().equals(roomId.strip())
              && booking.getTimeSlot().overlaps(requestedSlot)) {
        result.add(booking);
      }
    }
    return result;
  }
}