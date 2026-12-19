package org.airtribe.meditrack.enums;

/**
 * Lifecycle states of an appointment.
 *
 * <p>Allowed transitions (enforced by {@code Appointment}):</p>
 * <ul>
 *   <li>New appointments start as {@link #BOOKED}.</li>
 *   <li>{@link #BOOKED} to {@link #CONFIRMED} or {@link #CANCELLED}.</li>
 *   <li>{@link #CONFIRMED} to {@link #CANCELLED} or {@link #COMPLETED}.</li>
 *   <li>{@link #CANCELLED} and {@link #COMPLETED} are terminal.</li>
 *   <li>Setting the current status again is a no-op.</li>
 * </ul>
 *
 * <p>Persist values using {@link #name()}, never {@link #ordinal()}.</p>
 */
public enum AppointmentStatus {
    BOOKED,
    CONFIRMED,
    CANCELLED,
    COMPLETED
}