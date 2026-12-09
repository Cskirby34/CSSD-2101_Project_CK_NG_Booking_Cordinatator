package com.studyroom.booking.model;

import java.util.Objects;

/**
 * Immutable entity representing an authorized user who can reserve study rooms.
 *
 * <p>Equality is defined by unique {@code bookerId} identity.</p>
 */
public final class Booker {

    private final String bookerId;
    private final String name;
    private final String email;

    /**
     * Constructs a validated {@code Booker}.
     *
     * @param bookerId unique user identifier
     * @param name     full display name of the booker
     * @param email    valid contact email address
     * @throws NullPointerException     if any argument is null
     * @throws IllegalArgumentException if any field is blank or {@code email} has invalid syntax
     */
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

    /**
     * Returns the unique identifier for this booker.
     *
     * @return stripped non-blank booker ID
     */
    public String getBookerId() {
        return bookerId;
    }

    /**
     * Returns the display name of this booker.
     *
     * @return stripped non-blank name
     */
    public String getName() {
        return name;
    }
    /**
     * Returns the email address of this booker.
     *
     * @return validated email address
     */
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
