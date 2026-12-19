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
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/** CRUD and overloaded search tests for {@link PatientService}. */
class PatientServiceTest {

    private DataStore<Patient> patients;
    private DataStore<Appointment> appointments;
    private PatientService service;

    @BeforeEach
    void setUp() {
        patients = new DataStore<>(Patient::getId);
        appointments = new DataStore<>(Appointment::getId);
        service = new PatientService(patients, appointments, IdGenerator.getInstance());
    }

    @Test
    void createStoresPatientWithGeneratedId() throws InvalidDataException {
        Patient p = service.createPatient("Asha Rao", 34, "9876543210", "asha@mail.com");
        assertTrue(p.getId().startsWith("PAT-"));
        assertEquals(1, service.getAllPatients().size());
        assertSame(p, service.getPatientById(p.getId()).get());
        TestRunner.check("PatientService create + read", patients.size() == 1);
    }

    @Test
    void createRejectsInvalidData() {
        assertThrows(InvalidDataException.class, () -> service.createPatient(" ", 30, "1", "a@b.com"));
        assertTrue(service.getAllPatients().isEmpty());
    }

    @Test
    void updateChangesFieldsButKeepsId() throws InvalidDataException {
        Patient p = service.createPatient("Asha Rao", 34, "9876543210", "asha@mail.com");
        Patient updated = service.updatePatient(p.getId(), "Asha R", 35, "9999999999", "asha@new.com");
        assertEquals(p.getId(), updated.getId());
        assertEquals("Asha R", service.getPatientById(p.getId()).get().getName());
        assertEquals(35, updated.getAge());
    }

    @Test
    void updateWithBadValueLeavesPatientUnchanged() throws InvalidDataException {
        Patient p = service.createPatient("Asha Rao", 34, "9876543210", "asha@mail.com");
        assertThrows(InvalidDataException.class,
                () -> service.updatePatient(p.getId(), "New Name", -5, "1", "x@y.com"));
        assertEquals("Asha Rao", p.getName());
        assertThrows(NoSuchElementException.class,
                () -> service.updatePatient("PAT-0", "A", 1, "1", "a@b.com"));
    }

    @Test
    void deleteRemovesOrReturnsFalse() throws InvalidDataException {
        Patient p = service.createPatient("Asha Rao", 34, "9876543210", "asha@mail.com");
        assertTrue(service.deletePatient(p.getId()));
        assertFalse(service.deletePatient(p.getId()));
        assertFalse(service.getPatientById(p.getId()).isPresent());
    }

    @Test
    void deleteBlockedWhenAppointmentsExist() throws InvalidDataException {
        Patient p = service.createPatient("Asha Rao", 34, "9876543210", "asha@mail.com");
        Doctor d = new Doctor("DOC-T1", "Dr Mehta", 50, "1", "m@c.com",
                Specialization.CARDIOLOGY, new BigDecimal("500"));
        appointments.add(new Appointment("APT-T1", p, d, LocalDateTime.now().plusDays(1), "Checkup"));
        assertThrows(IllegalStateException.class, () -> service.deletePatient(p.getId()));
        assertTrue(service.getPatientById(p.getId()).isPresent());
    }

    @Test
    void overloadedSearchByIdAgeAndName() throws InvalidDataException {
        Patient asha = service.createPatient("Asha Rao", 34, "1", "a@a.com");
        service.createPatient("Ravi Kumar", 34, "2", "r@r.com");
        service.createPatient("Ashok Jain", 60, "3", "j@j.com");

        // overload 1: by ID (exact)
        assertEquals(List.of(asha), service.searchPatient(asha.getId()));
        assertTrue(service.searchPatient("PAT-0").isEmpty());

        // overload 2: by age (exact)
        assertEquals(2, service.searchPatient(34).size());

        // overload 3: by name, exact or partial, ignoring case
        assertEquals(1, service.searchPatient("asha rao", false).size());
        assertEquals(0, service.searchPatient("asha", false).size());
        assertEquals(2, service.searchPatient("ASH", true).size());
        assertTrue(service.searchPatient("  ", true).isEmpty());
        TestRunner.check("searchPatient overloads", service.searchPatient(60).size() == 1);
    }

    @Test
    void constructorRejectsNulls() {
        assertThrows(IllegalArgumentException.class,
                () -> new PatientService(null, appointments, IdGenerator.getInstance()));
    }
}
