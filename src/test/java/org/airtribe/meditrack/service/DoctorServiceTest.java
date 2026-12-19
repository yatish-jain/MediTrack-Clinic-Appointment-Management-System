package org.airtribe.meditrack.service;

import org.airtribe.meditrack.entity.Appointment;
import org.airtribe.meditrack.entity.Doctor;
import org.airtribe.meditrack.entity.Patient;
import org.airtribe.meditrack.enums.Specialization;
import org.airtribe.meditrack.exception.InvalidDataException;
import org.airtribe.meditrack.test.TestRunner;
import org.airtribe.meditrack.util.DataStore;
import org.airtribe.meditrack.util.IdGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/** CRUD, search, sorting and analytics tests for {@link DoctorService}. */
class DoctorServiceTest {

    private DataStore<Appointment> appointments;
    private DoctorService service;
    private Doctor mehta;
    private Doctor bose;
    private Doctor khan;

    @BeforeEach
    void setUp() throws InvalidDataException {
        appointments = new DataStore<>(Appointment::getId);
        service = new DoctorService(new DataStore<>(Doctor::getId), appointments, IdGenerator.getInstance());
        mehta = service.createDoctor("Dr Mehta", 50, "1", "m@c.com", Specialization.CARDIOLOGY, new BigDecimal("800"));
        bose = service.createDoctor("dr bose", 45, "2", "b@c.com", Specialization.DERMATOLOGY, new BigDecimal("500"));
        khan = service.createDoctor("Dr Khan", 40, "3", "k@c.com", Specialization.CARDIOLOGY, new BigDecimal("500"));
    }

    @Test
    void createAndRead() {
        assertTrue(mehta.getId().startsWith("DOC-"));
        assertEquals(3, service.getAllDoctors().size());
        assertSame(bose, service.getDoctorById(bose.getId()).get());
    }

    @Test
    void updateAndDelete() throws InvalidDataException {
        service.updateDoctor(bose.getId(), "Dr Bose", 46, "2", "b@c.com",
                Specialization.NEUROLOGY, new BigDecimal("650"));
        assertEquals(Specialization.NEUROLOGY, bose.getSpecialization());
        assertEquals(new BigDecimal("650"), bose.getConsultationFee());
        assertThrows(InvalidDataException.class, () -> service.updateDoctor(bose.getId(), "Dr Bose", 46, "2",
                "b@c.com", Specialization.NEUROLOGY, new BigDecimal("-1")));
        assertEquals(new BigDecimal("650"), bose.getConsultationFee());
        assertThrows(NoSuchElementException.class, () -> service.updateDoctor("DOC-0", "A", 30, "1",
                "a@b.com", Specialization.OTHER, BigDecimal.ONE));
        assertTrue(service.deleteDoctor(bose.getId()));
        assertFalse(service.deleteDoctor(bose.getId()));
    }

    @Test
    void deleteBlockedWhenAppointmentsExist() throws InvalidDataException {
        Patient p = new Patient("PAT-T1", "Asha", 30, "1", "a@a.com");
        appointments.add(new Appointment("APT-T2", p, mehta, LocalDateTime.now().plusDays(1), "Chest pain"));
        assertThrows(IllegalStateException.class, () -> service.deleteDoctor(mehta.getId()));
    }

    @Test
    void searchThroughSearchableIgnoresCase() {
        assertEquals(List.of(mehta), service.searchDoctors("MEHTA"));
        assertEquals(2, service.searchDoctors("cardio").size());
        assertTrue(service.searchDoctors(" ").isEmpty());
        TestRunner.check("Doctor dynamic search", service.searchDoctors("derma").size() == 1);
    }

    @Test
    void sortByFeeThenNameAndByName() {
        List<String> byFee = service.getDoctorsSortedByFee().stream()
                .map(Doctor::getName).collect(Collectors.toList());
        assertEquals(List.of("dr bose", "Dr Khan", "Dr Mehta"), byFee);
        List<String> byName = service.getDoctorsSortedByName().stream()
                .map(Doctor::getName).collect(Collectors.toList());
        assertEquals(List.of("dr bose", "Dr Khan", "Dr Mehta"), byName);
        assertNotSame(service.getAllDoctors(), service.getDoctorsSortedByFee());
    }

    @Test
    void streamFilterAndAverage() throws InvalidDataException {
        assertEquals(2, service.getDoctorsBySpecialization(Specialization.CARDIOLOGY).size());
        assertTrue(service.getDoctorsBySpecialization(null).isEmpty());
        assertEquals(600.0, service.getAverageConsultationFee(), 0.0001);
        DoctorService empty = new DoctorService(new DataStore<>(Doctor::getId), appointments, IdGenerator.getInstance());
        assertEquals(0.0, empty.getAverageConsultationFee());
    }

    @Test
    void countAppointmentsPerDoctorExcludesCancelled() throws InvalidDataException {
        Patient p = new Patient("PAT-T2", "Asha", 30, "1", "a@a.com");
        Appointment a1 = new Appointment("APT-T3", p, mehta, LocalDateTime.now().plusDays(1), "A");
        Appointment a2 = new Appointment("APT-T4", p, mehta, LocalDateTime.now().plusDays(2), "B");
        Appointment a3 = new Appointment("APT-T5", p, khan, LocalDateTime.now().plusDays(3), "C");
        a3.cancel();
        Map<String, Long> counts = service.countAppointmentsPerDoctor(List.of(a1, a2, a3));
        assertEquals(2L, counts.get(mehta.getId()));
        assertNull(counts.get(khan.getId()));
        assertTrue(service.countAppointmentsPerDoctor(null).isEmpty());
        TestRunner.check("Appointments per doctor", counts.size() == 1);
    }
}
