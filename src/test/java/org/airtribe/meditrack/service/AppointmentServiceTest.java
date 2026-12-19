package org.airtribe.meditrack.service;

import org.airtribe.meditrack.entity.Appointment;
import org.airtribe.meditrack.entity.Doctor;
import org.airtribe.meditrack.entity.Patient;
import org.airtribe.meditrack.enums.AppointmentStatus;
import org.airtribe.meditrack.enums.Specialization;
import org.airtribe.meditrack.exception.AppointmentNotFoundException;
import org.airtribe.meditrack.exception.InvalidDataException;
import org.airtribe.meditrack.interfaces.AppointmentListener;
import org.airtribe.meditrack.test.TestRunner;
import org.airtribe.meditrack.util.DataStore;
import org.airtribe.meditrack.util.IdGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Booking, status changes, queries, analytics and listener tests for {@link AppointmentService}. */
class AppointmentServiceTest {

    /** Records every event it receives. */
    private static final class RecordingListener implements AppointmentListener {
        final List<String> events = new ArrayList<>();
        final List<Appointment> received = new ArrayList<>();

        @Override
        public void onAppointmentBooked(Appointment appointment) {
            events.add("BOOKED:" + appointment.getId());
            received.add(appointment);
        }

        @Override
        public void onAppointmentCancelled(Appointment appointment) {
            events.add("CANCELLED:" + appointment.getId());
            received.add(appointment);
        }
    }

    private DataStore<Appointment> store;
    private AppointmentService service;
    private Patient patient;
    private Doctor doctor;
    private RecordingListener listener;
    private final LocalDateTime tomorrow = LocalDateTime.now().plusDays(1).withSecond(0).withNano(0);

    @BeforeEach
    void setUp() throws InvalidDataException {
        IdGenerator ids = IdGenerator.getInstance();
        store = new DataStore<>(Appointment::getId);
        PatientService patients = new PatientService(new DataStore<>(Patient::getId), store, ids);
        DoctorService doctors = new DoctorService(new DataStore<>(Doctor::getId), store, ids);
        service = new AppointmentService(store, patients, doctors, ids);
        patient = patients.createPatient("Asha Rao", 34, "1", "a@a.com");
        doctor = doctors.createDoctor("Dr Mehta", 50, "2", "m@c.com", Specialization.CARDIOLOGY, new BigDecimal("800"));
        listener = new RecordingListener();
        service.addAppointmentListener(listener);
    }

    @Test
    void bookSavesAppointmentAsBookedAndNotifies() throws InvalidDataException {
        Appointment a = service.bookAppointment(patient.getId(), doctor.getId(), tomorrow, "Chest pain");
        assertTrue(a.getId().startsWith("APT-"));
        assertEquals(AppointmentStatus.BOOKED, a.getStatus());
        assertSame(a, service.getAppointmentById(a.getId()).get());
        assertEquals(List.of("BOOKED:" + a.getId()), listener.events);
        assertNotSame(a, listener.received.get(0), "listeners get a clone, not the stored object");
        TestRunner.check("Booking notifies listeners", listener.events.size() == 1);
    }

    @Test
    void bookWithUnknownPatientOrDoctorFails() {
        assertThrows(InvalidDataException.class,
                () -> service.bookAppointment("PAT-0", doctor.getId(), tomorrow, "x"));
        assertThrows(InvalidDataException.class,
                () -> service.bookAppointment(patient.getId(), "DOC-0", tomorrow, "x"));
        assertThrows(InvalidDataException.class,
                () -> service.bookAppointment(patient.getId(), doctor.getId(), null, "x"));
        assertTrue(service.getAllAppointments().isEmpty());
        assertTrue(listener.events.isEmpty());
    }

    @Test
    void confirmThenCancel() throws Exception {
        Appointment a = service.bookAppointment(patient.getId(), doctor.getId(), tomorrow, "Checkup");
        assertEquals(AppointmentStatus.CONFIRMED, service.confirmAppointment(a.getId()).getStatus());
        assertEquals(AppointmentStatus.CANCELLED, service.cancelAppointment(a.getId()).getStatus());
        assertEquals(List.of("BOOKED:" + a.getId(), "CANCELLED:" + a.getId()), listener.events);
    }

    @Test
    void cancellingTwiceNotifiesOnlyOnce() throws Exception {
        Appointment a = service.bookAppointment(patient.getId(), doctor.getId(), tomorrow, "Checkup");
        service.cancelAppointment(a.getId());
        service.cancelAppointment(a.getId());
        assertEquals(2, listener.events.size());
    }

    @Test
    void invalidTransitionThrowsIllegalState() throws Exception {
        Appointment a = service.bookAppointment(patient.getId(), doctor.getId(), tomorrow, "Checkup");
        service.cancelAppointment(a.getId());
        assertThrows(IllegalStateException.class, () -> service.confirmAppointment(a.getId()));
    }

    @Test
    void missingAppointmentThrowsNotFound() {
        assertThrows(AppointmentNotFoundException.class, () -> service.confirmAppointment("APT-0"));
        assertThrows(AppointmentNotFoundException.class, () -> service.cancelAppointment(null));
        assertFalse(service.getAppointmentById("APT-0").isPresent());
    }

    @Test
    void queriesAndStatusAnalytics() throws Exception {
        Appointment a1 = service.bookAppointment(patient.getId(), doctor.getId(), tomorrow, "A");
        service.bookAppointment(patient.getId(), doctor.getId(), tomorrow.plusHours(1), "B");
        service.confirmAppointment(a1.getId());
        assertEquals(2, service.getAppointmentsByPatient(patient.getId()).size());
        assertEquals(2, service.getAppointmentsByDoctor(doctor.getId()).size());
        assertEquals(1, service.getAppointmentsByStatus(AppointmentStatus.CONFIRMED).size());
        Map<AppointmentStatus, Long> counts = service.countAppointmentsByStatus();
        assertEquals(1L, counts.get(AppointmentStatus.BOOKED));
        assertEquals(1L, counts.get(AppointmentStatus.CONFIRMED));
        assertEquals(0L, counts.get(AppointmentStatus.CANCELLED));
        assertEquals(AppointmentStatus.values().length, counts.size());
        TestRunner.check("Count by status", counts.get(AppointmentStatus.COMPLETED) == 0L);
    }

    @Test
    void listenerRegistrationRules() throws InvalidDataException {
        assertThrows(IllegalArgumentException.class, () -> service.addAppointmentListener(null));
        service.addAppointmentListener(listener); // duplicate ignored
        service.bookAppointment(patient.getId(), doctor.getId(), tomorrow, "A");
        assertEquals(1, listener.events.size());

        service.removeAppointmentListener(listener);
        service.removeAppointmentListener(listener); // safe to repeat
        service.bookAppointment(patient.getId(), doctor.getId(), tomorrow, "B");
        assertEquals(1, listener.events.size());
    }

    @Test
    void failingListenerDoesNotBlockOthersOrUndoBooking() throws InvalidDataException {
        service.shutdown();
        service.addAppointmentListener(new AppointmentListener() {
            @Override
            public void onAppointmentBooked(Appointment appointment) {
                throw new RuntimeException("boom");
            }

            @Override
            public void onAppointmentCancelled(Appointment appointment) {
            }
        });
        service.addAppointmentListener(listener);
        Appointment a = service.bookAppointment(patient.getId(), doctor.getId(), tomorrow, "A");
        assertTrue(store.findById(a.getId()).isPresent());
        assertEquals(1, listener.events.size());
    }

    @Test
    void shutdownClearsListeners() throws InvalidDataException {
        service.shutdown();
        service.bookAppointment(patient.getId(), doctor.getId(), tomorrow, "A");
        assertTrue(listener.events.isEmpty());
    }
}
