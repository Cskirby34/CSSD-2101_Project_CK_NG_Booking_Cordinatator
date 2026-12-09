package com.studyroom.booking.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents an immutable time interval.
 *
 * The interval includes its start and excludes its end.
 * Therefore, adjacent time slots do not overlap.
 */
public final class TimeSlot {

    private final LocalDateTime start;
    private final LocalDateTime end;

    /**
     * Creates a valid time slot.
     *
     * @param start the beginning of the interval
     * @param end the end of the interval
     * @throws NullPointerException if either argument is null
     * @throws IllegalArgumentException if end is not after start
     */
    public TimeSlot(LocalDateTime start, LocalDateTime end) {
        this.start = Objects.requireNonNull(start, "Start time cannot be null");
        this.end = Objects.requireNonNull(end, "End time cannot be null");
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
    }

    /**
     * Returns the start time for the booking.
     */
    public LocalDateTime getStart() {
        return start;
    }

    /**
     * Returns the end time for the booking.
     */
    public LocalDateTime getEnd() {
        return end;
    }

    /**
     * Returns the duration between start and end.
     */
    public Duration getDuration() {
        return Duration.between(start, end);
    }

    /**
     * Checks whether this interval overlaps another interval.
     *
     * @param other the interval to compare
     * @return true if the intervals overlap
     * @throws NullPointerException if {@code other} is null
     */
    public boolean overlaps(TimeSlot other) {
        Objects.requireNonNull(other, "TimeSlot cannot be null");
        return start.isBefore(other.end) && other.start.isBefore(end);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj){
            return true;
        }
        if (!(obj instanceof TimeSlot other)){
            return false;
        }
        return start.equals(other.start) && end.equals(other.end);
    }

    @Override
    public int hashCode() {
        return Objects.hash(start, end);
    }

    @Override
    public String toString() {
        return start + " to " + end;
    }
}
