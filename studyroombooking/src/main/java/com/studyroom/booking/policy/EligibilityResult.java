package com.studyroom.booking.policy;

import java.util.Objects;

/**
 * The result of checking whether a booking is allowed.
 */
public final class EligibilityResult {

    private final boolean eligible;
    private final String reason;

    private EligibilityResult(boolean eligible, String reason) {
        this.eligible = eligible;
        this.reason = reason;
    }

    /**
     * Creates a result for an allowed booking.
     */
    public static EligibilityResult approved() {
        return new EligibilityResult(true, "");
    }

    /**
     * Creates a rejected eligibility result with a diagnostic message.
     *
     * @param reason human-readable explanation of why the booking was denied
     * @return an {@code EligibilityResult} with {@code isEligible() == false}
     * @throws NullPointerException     if {@code reason} is null
     * @throws IllegalArgumentException if {@code reason} is blank
     */
    public static EligibilityResult rejected(String reason) {
        Objects.requireNonNull(reason, "Reason cannot be null");
        if (reason.isBlank()) {
            throw new IllegalArgumentException("Rejection reason cannot be blank");
        }
        return new EligibilityResult(false, reason.strip());
    }
    
    public boolean isEligible() {
        return eligible;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof EligibilityResult other)) {
            return false;
        }
        return eligible == other.eligible && reason.equals(other.reason);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eligible, reason);
    }

    @Override
    public String toString() {
        return eligible ? "Eligible" : "Not eligible: " + reason;
    }
}
