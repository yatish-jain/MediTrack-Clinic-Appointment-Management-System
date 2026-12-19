package org.airtribe.meditrack.interfaces;

import org.airtribe.meditrack.entity.Appointment;

/**
 * Receives appointment lifecycle events.
 *
 * <p>Implementations should not throw. The publishing service isolates listener
 * failures so one failing listener cannot undo a saved appointment.</p>
 */
public interface AppointmentListener {

    /**
     * Called after an appointment has been booked and stored.
     *
     * @param appointment the booked appointment (a shallow clone)
     */
    void onAppointmentBooked(Appointment appointment);

    /**
     * Called after an appointment has been cancelled.
     *
     * @param appointment the cancelled appointment (a shallow clone)
     */
    void onAppointmentCancelled(Appointment appointment);
}