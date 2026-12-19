package org.airtribe.meditrack;

import org.airtribe.meditrack.constants.Constants;
import org.airtribe.meditrack.enums.AppointmentStatus;
import org.airtribe.meditrack.enums.Specialization;
import org.airtribe.meditrack.exception.AppointmentNotFoundException;
import org.airtribe.meditrack.exception.InvalidDataException;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests for constants, enums and custom exceptions. */
class FoundationTypesTest {

    // ---- Constants ------------------------------------------------------

    @Test
    void constantsHaveContractedDefaults() {
        assertEquals(0, Constants.TAX_RATE.compareTo(BigDecimal.ZERO));
        assertEquals("data", Constants.DATA_DIRECTORY);
        assertEquals("data/patients.csv", Constants.PATIENT_CSV_PATH);
        assertEquals("data/doctors.csv", Constants.DOCTOR_CSV_PATH);
        assertEquals("data/appointments.csv", Constants.APPOINTMENT_CSV_PATH);
        assertEquals("data/meditrack.ser", Constants.SERIALIZED_DATA_PATH);
        assertEquals("yyyy-MM-dd", Constants.DATE_PATTERN);
        assertEquals("yyyy-MM-dd HH:mm", Constants.DATE_TIME_PATTERN);
        assertEquals(LocalTime.of(9, 0), Constants.CLINIC_OPEN_TIME);
        assertEquals(LocalTime.of(17, 0), Constants.CLINIC_CLOSE_TIME);
        assertEquals(30, Constants.APPOINTMENT_SLOT_MINUTES);
    }

    @Test
    void datePatternsFormatAsExpected() {
        assertEquals("2027-01-05",
                LocalDate.of(2027, 1, 5).format(DateTimeFormatter.ofPattern(Constants.DATE_PATTERN)));
        assertEquals("2027-01-15 10:30",
                LocalDateTime.of(2027, 1, 15, 10, 30)
                        .format(DateTimeFormatter.ofPattern(Constants.DATE_TIME_PATTERN)));
    }

    @Test
    void constantsCannotBeInstantiatedEvenByReflection() throws Exception {
        Constructor<Constants> constructor = Constants.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        InvocationTargetException error = assertThrows(InvocationTargetException.class,
                () -> constructor.newInstance());
        assertInstanceOf(AssertionError.class, error.getCause());
    }

    // ---- Enums ----------------------------------------------------------

    @Test
    void specializationHasTwelveValuesThatRoundTripByName() {
        assertEquals(12, Specialization.values().length);
        for (Specialization specialization : Specialization.values()) {
            assertSame(specialization, Specialization.valueOf(specialization.name()));
        }
        assertEquals("GENERAL_PHYSICIAN", Specialization.GENERAL_PHYSICIAN.name());
        assertEquals("EMERGENCY_MEDICINE", Specialization.EMERGENCY_MEDICINE.name());
    }

    @Test
    void appointmentStatusHasFourValuesThatRoundTripByName() {
        assertEquals(4, AppointmentStatus.values().length);
        for (AppointmentStatus status : AppointmentStatus.values()) {
            assertSame(status, AppointmentStatus.valueOf(status.name()));
        }
    }

    // ---- Exceptions -----------------------------------------------------

    @Test
    void invalidDataExceptionSupportsMessageAndCause() {
        Throwable cause = new RuntimeException("root cause");
        InvalidDataException withCause = new InvalidDataException("bad data", cause);
        assertEquals("bad data", withCause.getMessage());
        assertSame(cause, withCause.getCause());

        InvalidDataException messageOnly = new InvalidDataException("just a message");
        assertEquals("just a message", messageOnly.getMessage());
        assertNull(messageOnly.getCause());
    }

    @Test
    void appointmentNotFoundExceptionSupportsMessageAndCause() {
        Throwable cause = new IllegalArgumentException("lookup failed");
        AppointmentNotFoundException withCause = new AppointmentNotFoundException("missing", cause);
        assertEquals("missing", withCause.getMessage());
        assertSame(cause, withCause.getCause());

        AppointmentNotFoundException messageOnly = new AppointmentNotFoundException("APT-404");
        assertEquals("APT-404", messageOnly.getMessage());
        assertNull(messageOnly.getCause());
    }

    @Test
    void bothExceptionsAreChecked() {
        assertTrue(Exception.class.isAssignableFrom(InvalidDataException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(InvalidDataException.class));
        assertTrue(Exception.class.isAssignableFrom(AppointmentNotFoundException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(AppointmentNotFoundException.class));
    }
}