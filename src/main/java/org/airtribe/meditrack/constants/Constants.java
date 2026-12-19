package org.airtribe.meditrack.constants;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Shared application constants.
 *
 * <p>Values are assigned in a static initializer. The initializer only
 * computes values. It never creates files or starts threads.</p>
 *
 * <p>Defaults here are assignment/demo values, not real clinic, tax or
 * insurance policy.</p>
 */
public final class Constants {

    /** Tax rate. Kept at 0.00 until the team confirms a rate. */
    public static final BigDecimal TAX_RATE;

    /** Directory that holds persisted data. */
    public static final String DATA_DIRECTORY;

    /** Relative path of the patients CSV file. */
    public static final String PATIENT_CSV_PATH;

    /** Relative path of the doctors CSV file. */
    public static final String DOCTOR_CSV_PATH;

    /** Relative path of the appointments CSV file. */
    public static final String APPOINTMENT_CSV_PATH;

    /** Relative path of the Java-serialized data snapshot. */
    public static final String SERIALIZED_DATA_PATH;

    /** Pattern for date-only values. */
    public static final String DATE_PATTERN;

    /** Pattern for date-time values. */
    public static final String DATE_TIME_PATTERN;

    /** Clinic opening time used for slot suggestions. */
    public static final LocalTime CLINIC_OPEN_TIME;

    /** Clinic closing time used for slot suggestions. */
    public static final LocalTime CLINIC_CLOSE_TIME;

    /** Length of one appointment slot in minutes. */
    public static final int APPOINTMENT_SLOT_MINUTES;

    static {
        TAX_RATE = new BigDecimal("0.00");

        DATA_DIRECTORY = "data";
        PATIENT_CSV_PATH = DATA_DIRECTORY + "/patients.csv";
        DOCTOR_CSV_PATH = DATA_DIRECTORY + "/doctors.csv";
        APPOINTMENT_CSV_PATH = DATA_DIRECTORY + "/appointments.csv";
        SERIALIZED_DATA_PATH = DATA_DIRECTORY + "/meditrack.ser";

        DATE_PATTERN = "yyyy-MM-dd";
        DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm";

        CLINIC_OPEN_TIME = LocalTime.of(9, 0);
        CLINIC_CLOSE_TIME = LocalTime.of(17, 0);
        APPOINTMENT_SLOT_MINUTES = 30;
    }

    /** Utility class; not instantiable. */
    private Constants() {
        throw new AssertionError("Constants cannot be instantiated");
    }
}