package org.airtribe.meditrack.exception;

/**
 * Checked exception thrown when domain data fails validation.
 */
public class InvalidDataException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a message.
     *
     * @param message description of the validation failure
     */
    public InvalidDataException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and the underlying cause.
     *
     * @param message description of the validation failure
     * @param cause   the original exception being wrapped
     */
    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
    }
}