package com.studyroom.booking.model;

import java.util.Objects;

/**
 * Represents a person who can make room bookings.
 */
public final class Booker {

    private final String bookerId;
    private final String name;
    private final String email;

    public Booker(String bookerId, String name, String email) {
        this.bookerId = Objects.requireNonNull(bookerId, "Booker ID cannot be null").strip();
        this.name = Objects.requireNonNull(name, "Name cannot be null").strip();
        this.email = Objects.requireNonNull(email, "Email cannot be null").strip();

        if (bookerId.isBlank()) {
            throw new IllegalArgumentException("Booker ID cannot be blank");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }

        if (email.isBlank() || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Invalid email address");
        }
    }

    public String getBookerId() {
        return bookerId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Booker other)) return false;

        return bookerId.equals(other.bookerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookerId);
    }

    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}
