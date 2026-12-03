package com.studyroom.booking.respository;

import com.studyroom.booking.model.Booking;
import com.studyroom.booking.model.TimeSlot;

import java.util.List;
import java.util.Optional;

public interface BookingRepositroy {

  void save(Booking booking);

  Optional<Booking> findById(String bookingId);

  List<Booking> findOverLappingBookings(String roomId, TimeSlot requestedSlot);
}