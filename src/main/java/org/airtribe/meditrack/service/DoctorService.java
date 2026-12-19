package org.airtribe.meditrack.service;

import org.airtribe.meditrack.entity.Appointment;
import org.airtribe.meditrack.entity.Doctor;
import org.airtribe.meditrack.enums.AppointmentStatus;
import org.airtribe.meditrack.enums.Specialization;
import org.airtribe.meditrack.exception.InvalidDataException;
import org.airtribe.meditrack.util.DataStore;
import org.airtribe.meditrack.util.IdGenerator;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * CRUD, search, sorting and stream analytics for doctors.
 */
public class DoctorService {

    /** Prefix for doctor IDs, e.g. DOC-1. */
    public static final String ID_PREFIX = "DOC";

    /** Sorts by fee (lowest first), then by name. */
    public static final Comparator<Doctor> BY_FEE =
            Comparator.comparing(Doctor::getConsultationFee)
                    .thenComparing(Doctor::getName, String.CASE_INSENSITIVE_ORDER);

    /** Sorts by name, ignoring case. */
    public static final Comparator<Doctor> BY_NAME =
            Comparator.comparing(Doctor::getName, String.CASE_INSENSITIVE_ORDER);

    private final DataStore<Doctor> store;
    private final DataStore<Appointment> appointmentStore;
    private final IdGenerator idGenerator;

    /**
     * @param store            shared doctor store
     * @param appointmentStore shared appointment store (for delete protection)
     * @param idGenerator      shared ID generator
     * @throws IllegalArgumentException if any argument is null
     */
    public DoctorService(DataStore<Doctor> store,
                         DataStore<Appointment> appointmentStore, IdGenerator idGenerator) {
        this.store = requireArgument(store, "store");
        this.appointmentStore = requireArgument(appointmentStore, "appointmentStore");
        this.idGenerator = requireArgument(idGenerator, "idGenerator");
    }

    /**
     * Registers a new doctor with a generated ID.
     *
     * @return the saved doctor
     * @throws InvalidDataException if any value fails validation
     */
    public Doctor createDoctor(String name, int age, String phone, String email,
                               Specialization specialization, BigDecimal consultationFee)
            throws InvalidDataException {
        Doctor doctor = new Doctor(idGenerator.generateId(ID_PREFIX), name, age, phone, email,
                specialization, consultationFee);
        store.add(doctor);
        return doctor;
    }

    /**
     * @param id the doctor ID
     * @return the doctor, or empty if not found
     */
    public Optional<Doctor> getDoctorById(String id) {
        return store.findById(id);
    }

    /** @return all doctors in the order they were added */
    public List<Doctor> getAllDoctors() {
        return store.getAll();
    }

    /**
     * Updates every field of an existing doctor. The ID never changes.
     * All values are validated first, so a bad value leaves the doctor unchanged.
     *
     * @return the updated doctor
     * @throws InvalidDataException   if any value fails validation
     * @throws NoSuchElementException if no doctor has this ID
     */
    public Doctor updateDoctor(String id, String name, int age, String phone, String email,
                               Specialization specialization, BigDecimal consultationFee)
            throws InvalidDataException {
        Doctor existing = store.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Doctor not found: " + id));
        new Doctor(existing.getId(), name, age, phone, email, specialization, consultationFee);
        existing.setName(name);
        existing.setAge(age);
        existing.setPhone(phone);
        existing.setEmail(email);
        existing.setSpecialization(specialization);
        existing.setConsultationFee(consultationFee);
        store.update(existing);
        return existing;
    }

    /**
     * Deletes a doctor.
     *
     * @param id the doctor ID
     * @return true if deleted, false if no doctor has this ID
     * @throws IllegalStateException if any appointment still refers to this doctor
     */
    public boolean deleteDoctor(String id) {
        Optional<Doctor> doctor = store.findById(id);
        if (!doctor.isPresent()) {
            return false;
        }
        String doctorId = doctor.get().getId();
        boolean referenced = appointmentStore.getAll().stream()
                .anyMatch(a -> a.getDoctor().getId().equals(doctorId));
        if (referenced) {
            throw new IllegalStateException(
                    "Cannot delete doctor " + doctorId + ": appointments still refer to this doctor");
        }
        return store.remove(doctorId);
    }

    /**
     * Dynamic search through {@code Searchable}: matches name or specialization, ignoring case.
     *
     * @param query the text to look for
     * @return matching doctors, or an empty list for a blank query
     */
    public List<Doctor> searchDoctors(String query) {
        if (query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return store.getAll().stream()
                .filter(d -> d.matches(query))
                .collect(Collectors.toList());
    }

    /**
     * Stream filter: doctors with the given specialization.
     *
     * @param specialization the specialization; null returns an empty list
     * @return matching doctors
     */
    public List<Doctor> getDoctorsBySpecialization(Specialization specialization) {
        if (specialization == null) {
            return Collections.emptyList();
        }
        return store.getAll().stream()
                .filter(d -> d.getSpecialization() == specialization)
                .collect(Collectors.toList());
    }

    /** @return a new list sorted by fee (lowest first), then name */
    public List<Doctor> getDoctorsSortedByFee() {
        return store.getAll().stream().sorted(BY_FEE).collect(Collectors.toList());
    }

    /** @return a new list sorted by name, ignoring case */
    public List<Doctor> getDoctorsSortedByName() {
        return store.getAll().stream().sorted(BY_NAME).collect(Collectors.toList());
    }

    /**
     * Stream analytics: average consultation fee.
     *
     * @return the average fee, or 0.0 when there are no doctors
     */
    public double getAverageConsultationFee() {
        return store.getAll().stream()
                .mapToDouble(d -> d.getConsultationFee().doubleValue())
                .average()
                .orElse(0.0);
    }

    /**
     * Stream analytics: number of appointments per doctor, ignoring cancelled ones.
     *
     * @param appointments the appointments to count
     * @return a map from doctor ID to appointment count, sorted by doctor ID
     */
    public Map<String, Long> countAppointmentsPerDoctor(List<Appointment> appointments) {
        if (appointments == null) {
            return Collections.emptyMap();
        }
        return appointments.stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .collect(Collectors.groupingBy(a -> a.getDoctor().getId(),
                        TreeMap::new, Collectors.counting()));
    }

    private static <T> T requireArgument(T value, String name) {
        if (value == null) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value;
    }
}
