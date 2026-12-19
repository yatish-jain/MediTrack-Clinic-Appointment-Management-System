package org.airtribe.meditrack.entity;

import org.airtribe.meditrack.enums.AppointmentStatus;
import org.airtribe.meditrack.enums.Specialization;
import org.airtribe.meditrack.exception.InvalidDataException;
import org.airtribe.meditrack.test.TestRunner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppointmentTest {

    private static final LocalDateTime WHEN = LocalDateTime.of(2027, 1, 15, 10, 30);

    private static Patient patient() throws InvalidDataException {
        return new Patient("PAT-1", "Asha Verma", 34, "+91 98765 43210", "asha@example.com");
    }

    private static Doctor doctor() throws InvalidDataException {
        return new Doctor("DOC-1", "Dr. Ravi Kumar", 45, "+91 91234 56789", "ravi@clinic.com",
                Specialization.CARDIOLOGY, new BigDecimal("500.00"));
    }

    private static Appointment appointment() throws InvalidDataException {
        return new Appointment("APT-1", patient(), doctor(), WHEN, "Routine checkup");
    }

    // ---- construction ---------------------------------------------------

    @Test
    void newAppointmentStartsBookedWithGivenValues() throws InvalidDataException {
        Patient patient = patient();
        Doctor doctor = doctor();
        Appointment appointment = new Appointment("APT-1", patient, doctor, WHEN, "  Routine checkup ");
        assertEquals("APT-1", appointment.getId());
        assertSame(patient, appointment.getPatient());
        assertSame(doctor, appointment.getDoctor());
        assertEquals(WHEN, appointment.getAppointmentDateTime());
        assertEquals("Routine checkup", appointment.getReason());
        assertEquals(AppointmentStatus.BOOKED, appointment.getStatus());
    }

    @Test
    void constructorRejectsMissingValues() throws InvalidDataException {
        Patient patient = patient();
        Doctor doctor = doctor();
        assertThrows(InvalidDataException.class, () -> new Appointment(null, patient, doctor, WHEN, "Checkup"));
        assertThrows(InvalidDataException.class, () -> new Appointment("  ", patient, doctor, WHEN, "Checkup"));
        assertThrows(InvalidDataException.class, () -> new Appointment("APT-1", null, doctor, WHEN, "Checkup"));
        assertThrows(InvalidDataException.class, () -> new Appointment("APT-1", patient, null, WHEN, "Checkup"));
        assertThrows(InvalidDataException.class, () -> new Appointment("APT-1", patient, doctor, null, "Checkup"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void constructorRejectsBlankReason(String reason) throws InvalidDataException {
        Patient patient = patient();
        Doctor doctor = doctor();
        assertThrows(InvalidDataException.class, () -> new Appointment("APT-1", patient, doctor, WHEN, reason));
    }

    // ---- setters --------------------------------------------------------

    @Test
    void settersUpdateValidValues() throws InvalidDataException {
        Appointment appointment = appointment();
        LocalDateTime later = WHEN.plusDays(1);
        appointment.setAppointmentDateTime(later);
        appointment.setReason("Follow-up");
        assertEquals(later, appointment.getAppointmentDateTime());
        assertEquals("Follow-up", appointment.getReason());
    }

    @Test
    void invalidSettersThrowAndLeaveStateUnchanged() throws InvalidDataException {
        Appointment appointment = appointment();
        assertThrows(InvalidDataException.class, () -> appointment.setAppointmentDateTime(null));
        assertThrows(InvalidDataException.class, () -> appointment.setReason("  "));
        assertThrows(InvalidDataException.class, () -> appointment.setStatus(null));
        assertEquals(WHEN, appointment.getAppointmentDateTime());
        assertEquals("Routine checkup", appointment.getReason());
        assertEquals(AppointmentStatus.BOOKED, appointment.getStatus());
    }

    // ---- status transitions --------------------------------------------

    @Test
    void confirmMovesBookedToConfirmedAndIsIdempotent() throws InvalidDataException {
        Appointment appointment = appointment();
        appointment.confirm();
        assertEquals(AppointmentStatus.CONFIRMED, appointment.getStatus());
        appointment.confirm();
        assertEquals(AppointmentStatus.CONFIRMED, appointment.getStatus());
    }

    @Test
    void cancelWorksFromBookedAndConfirmedAndIsIdempotent() throws InvalidDataException {
        Appointment fromBooked = appointment();
        fromBooked.cancel();
        assertEquals(AppointmentStatus.CANCELLED, fromBooked.getStatus());
        fromBooked.cancel();
        assertEquals(AppointmentStatus.CANCELLED, fromBooked.getStatus());

        Appointment fromConfirmed = appointment();
        fromConfirmed.confirm();
        fromConfirmed.cancel();
        assertEquals(AppointmentStatus.CANCELLED, fromConfirmed.getStatus());
    }

    @Test
    void cancelledAppointmentIsTerminal() throws InvalidDataException {
        Appointment appointment = appointment();
        appointment.cancel();
        assertThrows(IllegalStateException.class, appointment::confirm);
        assertThrows(IllegalStateException.class, () -> appointment.setStatus(AppointmentStatus.BOOKED));
        assertThrows(IllegalStateException.class, () -> appointment.setStatus(AppointmentStatus.COMPLETED));
        assertEquals(AppointmentStatus.CANCELLED, appointment.getStatus());
    }

    @Test
    void completedAppointmentIsTerminal() throws InvalidDataException {
        Appointment appointment = appointment();
        appointment.confirm();
        appointment.setStatus(AppointmentStatus.COMPLETED);
        assertEquals(AppointmentStatus.COMPLETED, appointment.getStatus());
        assertThrows(IllegalStateException.class, appointment::cancel);
        assertThrows(IllegalStateException.class, appointment::confirm);
        assertEquals(AppointmentStatus.COMPLETED, appointment.getStatus());
    }

    @Test
    void bookedCannotJumpDirectlyToCompleted() throws InvalidDataException {
        Appointment appointment = appointment();
        assertThrows(IllegalStateException.class, () -> appointment.setStatus(AppointmentStatus.COMPLETED));
        assertEquals(AppointmentStatus.BOOKED, appointment.getStatus());
    }

    @Test
    void confirmedCannotReturnToBooked() throws InvalidDataException {
        Appointment appointment = appointment();
        appointment.confirm();
        assertThrows(IllegalStateException.class, () -> appointment.setStatus(AppointmentStatus.BOOKED));
        assertEquals(AppointmentStatus.CONFIRMED, appointment.getStatus());
    }

    @Test
    void settingTheCurrentStatusAgainIsANoOp() throws InvalidDataException {
        Appointment appointment = appointment();
        appointment.setStatus(AppointmentStatus.BOOKED);
        assertEquals(AppointmentStatus.BOOKED, appointment.getStatus());
    }

    @Test
    void statusTransitionMatrixMatchesContract() throws InvalidDataException {
        AppointmentStatus[] states = AppointmentStatus.values();
        // Rows are "from", columns are "to", both in declaration order:
        // BOOKED, CONFIRMED, CANCELLED, COMPLETED. The diagonal is a no-op.
        boolean[][] allowed = {
                {true, true, true, false},
                {false, true, true, true},
                {false, false, true, false},
                {false, false, false, true}
        };
        assertEquals(allowed.length, states.length);

        for (int from = 0; from < states.length; from++) {
            for (int to = 0; to < states.length; to++) {
                Appointment appointment = Appointment.restore(
                        "APT-M", patient(), doctor(), WHEN, "Matrix", states[from]);
                AppointmentStatus target = states[to];
                String description = states[from] + " -> " + target;
                if (allowed[from][to]) {
                    appointment.setStatus(target);
                    assertEquals(target, appointment.getStatus(), description);
                } else {
                    assertThrows(IllegalStateException.class,
                            () -> appointment.setStatus(target), description);
                    assertEquals(states[from], appointment.getStatus(), description);
                }
            }
        }
    }

    // ---- restore --------------------------------------------------------

    @Test
    void restoreKeepsTheStoredStatusWithoutSimulatingTransitions() throws InvalidDataException {
        Appointment completed = Appointment.restore("APT-5", patient(), doctor(), WHEN, "Old visit",
                AppointmentStatus.COMPLETED);
        assertEquals(AppointmentStatus.COMPLETED, completed.getStatus());
        assertEquals("APT-5", completed.getId());
        assertThrows(IllegalStateException.class, completed::confirm);

        Appointment cancelled = Appointment.restore("APT-6", patient(), doctor(), WHEN, "Old visit",
                AppointmentStatus.CANCELLED);
        assertEquals(AppointmentStatus.CANCELLED, cancelled.getStatus());
    }

    @Test
    void restoreRejectsNullStatusAndOtherMissingValues() throws InvalidDataException {
        Patient patient = patient();
        Doctor doctor = doctor();
        assertThrows(InvalidDataException.class,
                () -> Appointment.restore("APT-5", patient, doctor, WHEN, "Visit", null));
        assertThrows(InvalidDataException.class,
                () -> Appointment.restore("APT-5", null, doctor, WHEN, "Visit", AppointmentStatus.BOOKED));
        assertThrows(InvalidDataException.class,
                () -> Appointment.restore("APT-5", patient, doctor, WHEN, " ", AppointmentStatus.BOOKED));
    }

    // ---- equals / hashCode / toString ----------------------------------

    @Test
    void equalityIsByClassAndId() throws InvalidDataException {
        Appointment first = appointment();
        Appointment sameId = Appointment.restore("APT-1", patient(), doctor(), WHEN.plusDays(5),
                "Different", AppointmentStatus.CANCELLED);
        Appointment otherId = new Appointment("APT-2", patient(), doctor(), WHEN, "Routine checkup");

        assertEquals(first, sameId);
        assertEquals(first.hashCode(), sameId.hashCode());
        assertNotEquals(first, otherId);
        assertNotEquals(first, patient());
    }

    @Test
    void toStringContainsIdsAndStatus() throws InvalidDataException {
        String text = appointment().toString();
        assertTrue(text.contains("APT-1"));
        assertTrue(text.contains("PAT-1"));
        assertTrue(text.contains("DOC-1"));
        assertTrue(text.contains("BOOKED"));
    }

    // ---- shallow versus deep copy --------------------------------------

    @Test
    void cloneIsShallowAndDeepCopyIsDeep() throws InvalidDataException {
        Appointment original = appointment();
        Appointment shallow = original.clone();
        Appointment deep = original.deepCopy();

        // New appointment objects, equal by ID.
        assertNotSame(original, shallow);
        assertNotSame(original, deep);
        assertEquals(original, shallow);
        assertEquals(original, deep);

        // Shallow: the same Patient and Doctor instances.
        assertSame(original.getPatient(), shallow.getPatient());
        assertSame(original.getDoctor(), shallow.getDoctor());

        // Deep: new Patient and Doctor instances with equal identity and values.
        assertNotSame(original.getPatient(), deep.getPatient());
        assertNotSame(original.getDoctor(), deep.getDoctor());
        assertEquals(original.getPatient(), deep.getPatient());
        assertEquals(original.getDoctor(), deep.getDoctor());

        // Mutate the nested objects that the original holds.
        original.getPatient().setName("Changed Name");
        original.getDoctor().setConsultationFee(new BigDecimal("999.00"));

        // The shallow copy sees the change because it shares the nested objects.
        assertEquals("Changed Name", shallow.getPatient().getName());
        assertEquals(0, new BigDecimal("999.00").compareTo(shallow.getDoctor().getConsultationFee()));

        // The deep copy does not, because it owns separate nested objects.
        assertEquals("Asha Verma", deep.getPatient().getName());
        assertEquals(0, new BigDecimal("500.00").compareTo(deep.getDoctor().getConsultationFee()));

        TestRunner.check("Shallow clone shares the Patient reference",
                shallow.getPatient() == original.getPatient());
        TestRunner.check("Deep copy owns its own Patient object",
                deep.getPatient() != original.getPatient());
        TestRunner.check("Shallow clone sees a change made to the shared Patient",
                "Changed Name".equals(shallow.getPatient().getName()));
        TestRunner.check("Deep copy does not see a change made to the original Patient",
                "Asha Verma".equals(deep.getPatient().getName()));
    }

    @Test
    void cloningIsDifferentFromAssigningAReference() throws InvalidDataException {
        Appointment original = appointment();
        Appointment alias = original;
        Appointment shallow = original.clone();
        Appointment deep = original.deepCopy();

        original.confirm();

        assertSame(original, alias);
        assertEquals(AppointmentStatus.CONFIRMED, alias.getStatus());
        assertEquals(AppointmentStatus.BOOKED, shallow.getStatus());
        assertEquals(AppointmentStatus.BOOKED, deep.getStatus());

        shallow.cancel();
        deep.setReason("Changed on the deep copy");
        assertEquals(AppointmentStatus.CONFIRMED, original.getStatus());
        assertEquals("Routine checkup", original.getReason());
    }

    @Test
    void bothCopiesPreserveIdStatusDateTimeAndReason() throws InvalidDataException {
        Appointment original = Appointment.restore("APT-7", patient(), doctor(), WHEN, "Review",
                AppointmentStatus.CONFIRMED);
        for (Appointment copy : new Appointment[]{original.clone(), original.deepCopy()}) {
            assertEquals("APT-7", copy.getId());
            assertEquals(AppointmentStatus.CONFIRMED, copy.getStatus());
            assertEquals(WHEN, copy.getAppointmentDateTime());
            assertEquals("Review", copy.getReason());
        }
    }

    @Test
    void copyConstructorBehavesLikeDeepCopyAndRejectsNull() throws InvalidDataException {
        Appointment original = appointment();
        Appointment copy = new Appointment(original);
        assertNotSame(original, copy);
        assertNotSame(original.getPatient(), copy.getPatient());
        assertNotSame(original.getDoctor(), copy.getDoctor());
        assertEquals(original, copy);
        assertThrows(InvalidDataException.class, () -> new Appointment((Appointment) null));
    }

    @Test
    void deepCopyOfACancelledAppointmentStaysCancelled() throws InvalidDataException {
        Appointment original = appointment();
        original.cancel();
        assertEquals(AppointmentStatus.CANCELLED, original.deepCopy().getStatus());
        assertEquals(AppointmentStatus.CANCELLED, original.clone().getStatus());
    }
}