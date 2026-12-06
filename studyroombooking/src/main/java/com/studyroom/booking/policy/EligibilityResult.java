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
     * Creates a result for a rejected booking.
     *
     * @param reason why the booking is not allowed
     * @throws NullPointerException if reason is null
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
    public String toString() {
        return eligible ? "Eligible" : "Not eligible: " + reason;
    }
}
