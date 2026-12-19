package org.airtribe.meditrack.util;

import org.airtribe.meditrack.exception.InvalidDataException;

import java.math.BigDecimal;

/**
 * Central input validation helpers.
 *
 * <p>Every failure throws {@link InvalidDataException}. Required strings are
 * trimmed and returned.</p>
 */
public final class Validator {

    private static final String DEFAULT_FIELD_NAME = "Value";

    /** Utility class; not instantiable. */
    private Validator() {
        throw new AssertionError("Validator cannot be instantiated");
    }

    /**
     * Requires a non-null, non-blank string and returns it trimmed.
     *
     * @param value     the string to check
     * @param fieldName name used in the error message
     * @return the trimmed string
     * @throws InvalidDataException if the value is null or blank
     */
    public static String requireText(String value, String fieldName)
            throws InvalidDataException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidDataException(label(fieldName) + " is required and must not be blank");
        }
        return value.trim();
    }

    /**
     * Requires a non-null, non-blank identifier and returns it trimmed.
     * Uses the same rule as {@link #requireText(String, String)}.
     *
     * @param value     the identifier to check
     * @param fieldName name used in the error message
     * @return the trimmed identifier
     * @throws InvalidDataException if the value is null or blank
     */
    public static String requireId(String value, String fieldName)
            throws InvalidDataException {
        return requireText(value, fieldName);
    }

    /**
     * Requires an integer that is zero or greater.
     *
     * @param value     the number to check
     * @param fieldName name used in the error message
     * @return the same value
     * @throws InvalidDataException if the value is negative
     */
    public static int requireNonNegative(int value, String fieldName)
            throws InvalidDataException {
        if (value < 0) {
            throw new InvalidDataException(label(fieldName) + " must not be negative (was " + value + ")");
        }
        return value;
    }

    /**
     * Requires an integer greater than zero.
     *
     * @param value     the number to check
     * @param fieldName name used in the error message
     * @return the same value
     * @throws InvalidDataException if the value is zero or negative
     */
    public static int requirePositive(int value, String fieldName)
            throws InvalidDataException {
        if (value <= 0) {
            throw new InvalidDataException(label(fieldName) + " must be positive (was " + value + ")");
        }
        return value;
    }

    /**
     * Requires a non-null {@link BigDecimal} that is zero or greater.
     *
     * @param value     the amount to check
     * @param fieldName name used in the error message
     * @return the same reference
     * @throws InvalidDataException if the value is null or negative
     */
    public static BigDecimal requireNonNegative(BigDecimal value, String fieldName)
            throws InvalidDataException {
        if (value == null) {
            throw new InvalidDataException(label(fieldName) + " is required");
        }
        if (value.signum() < 0) {
            throw new InvalidDataException(label(fieldName) + " must not be negative (was " + value + ")");
        }
        return value;
    }

    /**
     * Requires a non-null reference and returns the same reference.
     *
     * @param value     the reference to check
     * @param fieldName name used in the error message
     * @param <T>       the reference type
     * @return the same reference
     * @throws InvalidDataException if the value is null
     */
    public static <T> T requireNonNull(T value, String fieldName)
            throws InvalidDataException {
        if (value == null) {
            throw new InvalidDataException(label(fieldName) + " is required");
        }
        return value;
    }

    /** Returns a usable field label even if the caller passed null or blank. */
    private static String label(String fieldName) {
        return (fieldName == null || fieldName.trim().isEmpty())
                ? DEFAULT_FIELD_NAME
                : fieldName.trim();
    }
}