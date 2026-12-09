package com.studyroom.booking.repository;

import com.studyroom.booking.model.Booking;
import com.studyroom.booking.model.TimeSlot;

import java.util.List;
import java.util.Optional;

/**
 * Repository abstraction decoupling domain services and policies from
 * reservation storage and query mechanics.
 */
public interface BookingRepository {
  /**
   * Persists a new booking or updates the state of an existing booking.
   *
   * @param booking the booking to store
   * @throws NullPointerException if {@code booking} is null
   */
  void save(Booking booking);
  
  /**
   * Retrieves a booking by its unique identifier.
   *
   * @param bookingId unique booking ID
   * @return an {@link Optional} containing the booking if found, or empty otherwise
   * @throws NullPointerException if {@code bookingId} is null
   */
  Optional<Booking> findById(String bookingId);

  List<Booking> findOverLappingBookings(String roomId, TimeSlot requestedSlot);
  
  /**
   * Finds all active ({@code CONFIRMED}) bookings currently held by a specific booker.
   *
   * @param bookerId unique booker identifier
   * @return list of active bookings for the user
   * @throws NullPointerException if {@code bookerId} is null
   */
  List<Booking> findActiveBookingsByBooker(String bookerId);
}
