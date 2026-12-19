package org.airtribe.meditrack.util;

import org.airtribe.meditrack.constants.Constants;
import org.airtribe.meditrack.exception.InvalidDataException;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Parses, formats and validates dates using the patterns in {@link Constants}
 * ({@code yyyy-MM-dd} and {@code yyyy-MM-dd HH:mm}).
 * Every failure becomes an {@link InvalidDataException} that keeps the original cause.
 */
public final class DateUtil {

    // "uuuu" + STRICT rejects impossible dates such as 2026-02-30
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter
            .ofPattern(Constants.DATE_PATTERN.replace("yyyy", "uuuu"))
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter
            .ofPattern(Constants.DATE_TIME_PATTERN.replace("yyyy", "uuuu"))
            .withResolverStyle(ResolverStyle.STRICT);

    private DateUtil() {
    }

    /**
     * Parses a date such as {@code 2026-12-25}.
     *
     * @param value the text to parse
     * @return the parsed date
     * @throws InvalidDataException if the text is blank or not a valid date
     */
    public static LocalDate parseDate(String value) throws InvalidDataException {
        String text = Validator.requireText(value, "date");
        try {
            return LocalDate.parse(text, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidDataException(
                    "Invalid date '" + text + "'. Expected format " + Constants.DATE_PATTERN, e);
        }
    }

    /**
     * Formats a date as {@code yyyy-MM-dd}.
     *
     * @param value the date to format
     * @return the formatted text
     * @throws InvalidDataException if the date is null or cannot be formatted
     */
    public static String formatDate(LocalDate value) throws InvalidDataException {
        Validator.requireNonNull(value, "date");
        try {
            return value.format(DATE_FORMAT);
        } catch (DateTimeException e) {
            throw new InvalidDataException("Cannot format date " + value, e);
        }
    }

    /**
     * Parses a date and time such as {@code 2026-12-25 10:30}.
     *
     * @param value the text to parse
     * @return the parsed date and time
     * @throws InvalidDataException if the text is blank or not valid
     */
    public static LocalDateTime parseDateTime(String value) throws InvalidDataException {
        String text = Validator.requireText(value, "date and time");
        try {
            return LocalDateTime.parse(text, DATE_TIME_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidDataException(
                    "Invalid date and time '" + text + "'. Expected format "
                            + Constants.DATE_TIME_PATTERN, e);
        }
    }

    /**
     * Formats a date and time as {@code yyyy-MM-dd HH:mm}.
     *
     * @param value the date and time to format
     * @return the formatted text
     * @throws InvalidDataException if the value is null or cannot be formatted
     */
    public static String formatDateTime(LocalDateTime value) throws InvalidDataException {
        Validator.requireNonNull(value, "date and time");
        try {
            return value.format(DATE_TIME_FORMAT);
        } catch (DateTimeException e) {
            throw new InvalidDataException("Cannot format date and time " + value, e);
        }
    }

    /**
     * Checks whether text is a valid date without throwing.
     *
     * @param value the text to check
     * @return true if {@link #parseDate(String)} would succeed
     */
    public static boolean isValidDate(String value) {
        try {
            parseDate(value);
            return true;
        } catch (InvalidDataException e) {
            return false;
        }
    }
}
