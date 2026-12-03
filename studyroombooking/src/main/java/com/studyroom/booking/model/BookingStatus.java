package com.studyroom.booking.model;

/**
 * Represents the lifecycle states of a booking.
 */
public enum BookingStatus {

    PENDING,
    CONFIRMED,
    CANCELLED,
    COMPLETED,
    PENDING_APPROVAL,
    REJECTED
}