package pl.beautysalon.appointment.pricing;

/**
 * Summary of a client's visits used to decide which discounts apply.
 *
 * @param scheduledVisits visits that are booked but not yet performed
 * @param completedVisits visits that have already taken place
 */
public record ClientHistory(long scheduledVisits, long completedVisits) {

    public long totalVisits() {
        return scheduledVisits + completedVisits;
    }
}
