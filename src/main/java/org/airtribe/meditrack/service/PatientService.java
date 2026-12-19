package org.airtribe.meditrack.service;

import org.airtribe.meditrack.entity.Appointment;
import org.airtribe.meditrack.entity.Patient;
import org.airtribe.meditrack.exception.InvalidDataException;
import org.airtribe.meditrack.util.DataStore;
import org.airtribe.meditrack.util.IdGenerator;

import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Create, read, update, delete and search operations for patients.
 * Uses the shared patient store; the shared appointment store is used only to stop
 * deleting a patient who still has appointments.
 */
public class PatientService {

    /** Prefix for patient IDs, e.g. PAT-1. */
    public static final String ID_PREFIX = "PAT";

    private final DataStore<Patient> store;
    private final DataStore<Appointment> appointmentStore;
    private final IdGenerator idGenerator;

    /**
     * @param store            shared patient store
     * @param appointmentStore shared appointment store (for delete protection)
     * @param idGenerator      shared ID generator
     * @throws IllegalArgumentException if any argument is null
     */
    public PatientService(DataStore<Patient> store,
                          DataStore<Appointment> appointmentStore, IdGenerator idGenerator) {
        this.store = requireArgument(store, "store");
        this.appointmentStore = requireArgument(appointmentStore, "appointmentStore");
        this.idGenerator = requireArgument(idGenerator, "idGenerator");
    }

    /**
     * Registers a new patient with a generated ID.
     *
     * @return the saved patient
     * @throws InvalidDataException if any value fails validation
     */
    public Patient createPatient(String name, int age, String phone, String email)
            throws InvalidDataException {
        Patient patient = new Patient(idGenerator.generateId(ID_PREFIX), name, age, phone, email);
        store.add(patient);
        return patient;
    }

    /**
     * @param id the patient ID
     * @return the patient, or empty if not found
     */
    public Optional<Patient> getPatientById(String id) {
        return store.findById(id);
    }

    /** @return all patients in the order they were added */
    public List<Patient> getAllPatients() {
        return store.getAll();
    }

    /**
     * Updates every field of an existing patient. The ID never changes.
     * All values are validated first, so a bad value leaves the patient unchanged.
     *
     * @return the updated patient
     * @throws InvalidDataException   if any value fails validation
     * @throws NoSuchElementException if no patient has this ID
     */
    public Patient updatePatient(String id, String name, int age, String phone, String email)
            throws InvalidDataException {
        Patient existing = store.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Patient not found: " + id));
        // Validate everything up front using a throwaway object
        new Patient(existing.getId(), name, age, phone, email);
        existing.setName(name);
        existing.setAge(age);
        existing.setPhone(phone);
        existing.setEmail(email);
        store.update(existing);
        return existing;
    }

    /**
     * Deletes a patient.
     *
     * @param id the patient ID
     * @return true if deleted, false if no patient has this ID
     * @throws IllegalStateException if any appointment still refers to this patient
     */
    public boolean deletePatient(String id) {
        Optional<Patient> patient = store.findById(id);
        if (!patient.isPresent()) {
            return false;
        }
        String patientId = patient.get().getId();
        boolean referenced = appointmentStore.getAll().stream()
                .anyMatch(a -> a.getPatient().getId().equals(patientId));
        if (referenced) {
            throw new IllegalStateException(
                    "Cannot delete patient " + patientId + ": appointments still refer to this patient");
        }
        return store.remove(patientId);
    }

    /**
     * Search overload 1: exact match on ID.
     *
     * @param id the patient ID
     * @return a list with the matching patient, or an empty list
     */
    public List<Patient> searchPatient(String id) {
        return store.findById(id)
                .map(Collections::singletonList)
                .orElse(Collections.emptyList());
    }

    /**
     * Search overload 2: exact match on age.
     *
     * @param age the age to match
     * @return patients with that age
     */
    public List<Patient> searchPatient(int age) {
        return store.getAll().stream()
                .filter(p -> p.getAge() == age)
                .collect(Collectors.toList());
    }

    /**
     * Search overload 3: by name, ignoring case.
     *
     * @param name    the name or part of the name
     * @param partial true for "contains" matching, false for an exact name match
     * @return matching patients, or an empty list for a blank name
     */
    public List<Patient> searchPatient(String name, boolean partial) {
        if (name == null || name.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String query = name.trim().toLowerCase();
        return store.getAll().stream()
                .filter(p -> partial
                        ? p.getName().toLowerCase().contains(query)
                        : p.getName().equalsIgnoreCase(query))
                .collect(Collectors.toList());
    }

    private static <T> T requireArgument(T value, String name) {
        if (value == null) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value;
    }
}
