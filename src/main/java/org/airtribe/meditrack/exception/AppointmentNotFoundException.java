package org.airtribe.meditrack.exception;

/**
 * Checked exception thrown when a requested appointment does not exist.
 */
public class AppointmentNotFoundException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a message.
     *
     * @param message description of the missing appointment
     */
    public AppointmentNotFoundException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and the underlying cause.
     *
     * @param message description of the missing appointment
     * @param cause   the original exception being wrapped
     */
    public AppointmentNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}