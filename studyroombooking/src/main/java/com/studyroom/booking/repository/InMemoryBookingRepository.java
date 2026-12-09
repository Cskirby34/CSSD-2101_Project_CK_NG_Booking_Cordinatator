package com.studyroom.booking.repository;

import com.studyroom.booking.model.Booking;
import com.studyroom.booking.model.BookingStatus;
import com.studyroom.booking.model.TimeSlot;

import java.util.*;

/**
 * Thread-safe in-memory implementation of {@link BookingRepository} backed by
 * a {@link LinkedHashMap} for deterministic iteration and O(1) ID lookup.
 */
public  class InMemoryBookingRepository implements BookingRepository {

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
              && booking.getStatus() == BookingStatus.CONFIRMED
              && booking.getTimeSlot().overlaps(requestedSlot)) {
        result.add(booking);
      }
    }
    return result;
  }

  @Override
  public List<Booking> findActiveBookingsByBooker(String bookerId) {
    Objects.requireNonNull(bookerId, "Booker ID cannot be null");

    List<Booking> result = new ArrayList<>();
    for (Booking booking : bookingsById.values()) {
      if (booking.getBooker().getBookerId().equals(bookerId.strip())
              && booking.getStatus() == BookingStatus.CONFIRMED) {
        result.add(booking);
      }
    }
    return result;
  }
}
