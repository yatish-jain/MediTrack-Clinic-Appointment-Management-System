package org.airtribe.meditrack.interfaces;

import org.airtribe.meditrack.entity.Appointment;
import org.airtribe.meditrack.entity.Doctor;
import org.airtribe.meditrack.entity.Patient;
import org.airtribe.meditrack.enums.Specialization;
import org.airtribe.meditrack.exception.InvalidDataException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InterfacesTest {

    // ---- Searchable default method -------------------------------------

    private final Searchable searchable = query -> true;

    @Test
    void matchesIgnoreCaseFindsSubstringsIgnoringCaseAndOuterWhitespace() {
        assertTrue(searchable.matchesIgnoreCase("Hello World", "WORLD"));
        assertTrue(searchable.matchesIgnoreCase("Hello World", "  hello "));
        assertTrue(searchable.matchesIgnoreCase("Hello World", "lo wo"));
    }

    @Test
    void matchesIgnoreCaseReturnsFalseForNullBlankOrMissingText() {
        assertFalse(searchable.matchesIgnoreCase(null, "world"));
        assertFalse(searchable.matchesIgnoreCase("Hello World", null));
        assertFalse(searchable.matchesIgnoreCase("Hello World", ""));
        assertFalse(searchable.matchesIgnoreCase("Hello World", "   "));
        assertFalse(searchable.matchesIgnoreCase("Hello World", "planet"));
    }

    // ---- Payable default method ----------------------------------------

    @Test
    void isPayableIsTrueForZeroAndPositiveTotals() {
        Payable positive = () -> new BigDecimal("10.00");
        Payable zero = () -> BigDecimal.ZERO;
        assertTrue(positive.isPayable());
        assertTrue(zero.isPayable());
    }

    @Test
    void isPayableIsFalseForNegativeOrNullTotals() {
        Payable negative = () -> new BigDecimal("-0.01");
        Payable missing = () -> null;
        assertFalse(negative.isPayable());
        assertFalse(missing.isPayable());
    }

    // ---- AppointmentListener -------------------------------------------

    @Test
    void appointmentListenerReceivesBookedAndCancelledEvents() throws InvalidDataException {
        List<String> events = new ArrayList<>();
        AppointmentListener listener = new AppointmentListener() {
            @Override
            public void onAppointmentBooked(Appointment appointment) {
                events.add("booked:" + appointment.getId());
            }

            @Override
            public void onAppointmentCancelled(Appointment appointment) {
                events.add("cancelled:" + appointment.getId());
            }
        };

        Patient patient = new Patient("PAT-1", "Asha Verma", 34, "+91 98765 43210", "asha@example.com");
        Doctor doctor = new Doctor("DOC-1", "Dr. Ravi Kumar", 45, "+91 91234 56789", "ravi@clinic.com",
                Specialization.CARDIOLOGY, new BigDecimal("500.00"));
        Appointment appointment = new Appointment("APT-9", patient, doctor,
                LocalDateTime.of(2027, 1, 15, 10, 30), "Checkup");

        listener.onAppointmentBooked(appointment.clone());
        appointment.cancel();
        listener.onAppointmentCancelled(appointment.clone());

        assertEquals(List.of("booked:APT-9", "cancelled:APT-9"), events);
    }
}