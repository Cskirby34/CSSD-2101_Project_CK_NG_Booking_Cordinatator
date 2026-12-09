package com.studyroom.booking.model;

import java.util.Objects;

/**
 * Domain entity representing a reservation of a {@link Room} by a {@link Booker}
 * during a specific {@link TimeSlot}.
 *
 * <p>Lifecycle transitions are strictly encapsulated: a booking begins as
 * {@link BookingStatus#PENDING} and may transition to {@link BookingStatus#CONFIRMED},
 * and subsequently to {@link BookingStatus#CANCELLED} or {@link BookingStatus#COMPLETED}.</p>
 */
public final class Booking {
    private final String bookingId;
    private final Room room;
    private final Booker booker;
    private final TimeSlot timeSlot;

    private BookingStatus status;

    /**
     * Creates a new reservation in the {@link BookingStatus#PENDING} state.
     *
     * @param bookingId unique reservation identifier
     * @param room      study room being reserved
     * @param booker    user requesting the reservation
     * @param timeSlot  requested reservation time window
     * @throws NullPointerException     if any argument is null
     * @throws IllegalArgumentException if {@code bookingId} is blank
     */
    public Booking(String bookingId, Room room, Booker booker, TimeSlot timeSlot) {
        this.bookingId = Objects.requireNonNull(bookingId, "Booking ID cannot be null").strip();

        if (this.bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID cannot be blank");
        }

        this.room = Objects.requireNonNull(room);
        this.booker = Objects.requireNonNull(booker);
        this.timeSlot = Objects.requireNonNull(timeSlot);
        this.status = BookingStatus.PENDING;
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

    /**
     * Confirms the pending booking.
     *
     * @throws IllegalArgumentException if status is not PENDING
     */
    public void confirm() {
        if (status != BookingStatus.PENDING) {
            throw new IllegalStateException("Only pending bookings can be confirmed");
        }

        status = BookingStatus.CONFIRMED;
    }

    /**
     * Cancels the booking.
     * Idemptent: if the booking is alreadt canceld, this mehtod does nothing
     *
     * @throws IllegalArgumentException if status is not CONFIRMED
     */
    public void cancel(){
        if (status==BookingStatus.CANCELLED){
            return;
        }
        if (status != BookingStatus.CONFIRMED){
            throw new IllegalStateException("Only Confrimed booking can be cancelled");
        }
        status = BookingStatus.CANCELLED;
    }

    /**
     * Marks a booking as completed.
     *
     * @throws IllegalArgumentException if status is not CONFIRMED
     */
    public void complete(){
        if (status != BookingStatus.CONFIRMED){
            throw new IllegalStateException("Only Confrimed booking can be completed");
        }
        status = BookingStatus.COMPLETED;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Booking other)) {
            return false;
        }

        return bookingId.equals(other.bookingId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingId);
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
