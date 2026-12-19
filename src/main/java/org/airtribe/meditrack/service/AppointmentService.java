package org.airtribe.meditrack.service;

import org.airtribe.meditrack.entity.Appointment;
import org.airtribe.meditrack.entity.Doctor;
import org.airtribe.meditrack.entity.Patient;
import org.airtribe.meditrack.enums.AppointmentStatus;
import org.airtribe.meditrack.exception.AppointmentNotFoundException;
import org.airtribe.meditrack.exception.InvalidDataException;
import org.airtribe.meditrack.interfaces.AppointmentListener;
import org.airtribe.meditrack.util.DataStore;
import org.airtribe.meditrack.util.IdGenerator;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

/**
 * Books, views, confirms and cancels appointments, and tells registered
 * {@link AppointmentListener}s when an appointment is booked or cancelled.
 */
public class AppointmentService {

    /** Prefix for appointment IDs, e.g. APT-1. */
    public static final String ID_PREFIX = "APT";

    private final DataStore<Appointment> store;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final IdGenerator idGenerator;
    private final CopyOnWriteArrayList<AppointmentListener> listeners = new CopyOnWriteArrayList<>();

    /**
     * @param store          shared appointment store
     * @param patientService used to look up patients when booking
     * @param doctorService  used to look up doctors when booking
     * @param idGenerator    shared ID generator
     * @throws IllegalArgumentException if any argument is null
     */
    public AppointmentService(DataStore<Appointment> store,
                              PatientService patientService, DoctorService doctorService,
                              IdGenerator idGenerator) {
        this.store = requireArgument(store, "store");
        this.patientService = requireArgument(patientService, "patientService");
        this.doctorService = requireArgument(doctorService, "doctorService");
        this.idGenerator = requireArgument(idGenerator, "idGenerator");
    }

    /**
     * Books a new appointment (status BOOKED) for an existing patient and doctor,
     * saves it, then notifies listeners.
     *
     * @return the saved appointment
     * @throws InvalidDataException if the patient or doctor does not exist, or a value is invalid
     */
    public Appointment bookAppointment(String patientId, String doctorId,
                                       LocalDateTime dateTime, String reason)
            throws InvalidDataException {
        Patient patient = patientService.getPatientById(patientId)
                .orElseThrow(() -> new InvalidDataException("Patient not found: " + patientId));
        Doctor doctor = doctorService.getDoctorById(doctorId)
                .orElseThrow(() -> new InvalidDataException("Doctor not found: " + doctorId));
        Appointment appointment = new Appointment(idGenerator.generateId(ID_PREFIX),
                patient, doctor, dateTime, reason);
        store.add(appointment);
        notifyListeners(appointment, AppointmentListener::onAppointmentBooked);
        return appointment;
    }

    /**
     * @param appointmentId the appointment ID
     * @return the appointment, or empty if not found
     */
    public Optional<Appointment> getAppointmentById(String appointmentId) {
        return store.findById(appointmentId);
    }

    /** @return all appointments in the order they were booked */
    public List<Appointment> getAllAppointments() {
        return store.getAll();
    }

    /**
     * Confirms a booked appointment.
     *
     * @return the updated appointment
     * @throws AppointmentNotFoundException if no appointment has this ID
     * @throws IllegalStateException        if the current status cannot move to CONFIRMED
     */
    public Appointment confirmAppointment(String appointmentId)
            throws AppointmentNotFoundException {
        Appointment appointment = findOrThrow(appointmentId);
        appointment.confirm();
        store.update(appointment);
        return appointment;
    }

    /**
     * Cancels an appointment. Listeners are told only if the status actually changes.
     *
     * @return the updated appointment
     * @throws AppointmentNotFoundException if no appointment has this ID
     * @throws IllegalStateException        if the current status cannot move to CANCELLED
     */
    public Appointment cancelAppointment(String appointmentId)
            throws AppointmentNotFoundException {
        Appointment appointment = findOrThrow(appointmentId);
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            return appointment;
        }
        appointment.cancel();
        store.update(appointment);
        notifyListeners(appointment, AppointmentListener::onAppointmentCancelled);
        return appointment;
    }

    /** @return appointments for one patient */
    public List<Appointment> getAppointmentsByPatient(String patientId) {
        if (patientId == null) {
            return Collections.emptyList();
        }
        String id = patientId.trim();
        return store.getAll().stream()
                .filter(a -> a.getPatient().getId().equals(id))
                .collect(Collectors.toList());
    }

    /** @return appointments for one doctor */
    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        if (doctorId == null) {
            return Collections.emptyList();
        }
        String id = doctorId.trim();
        return store.getAll().stream()
                .filter(a -> a.getDoctor().getId().equals(id))
                .collect(Collectors.toList());
    }

    /** @return appointments with the given status */
    public List<Appointment> getAppointmentsByStatus(AppointmentStatus status) {
        if (status == null) {
            return Collections.emptyList();
        }
        return store.getAll().stream()
                .filter(a -> a.getStatus() == status)
                .collect(Collectors.toList());
    }

    /**
     * Stream analytics: number of appointments in each status.
     *
     * @return a map containing every status, including those with a count of 0
     */
    public Map<AppointmentStatus, Long> countAppointmentsByStatus() {
        Map<AppointmentStatus, Long> counts = new EnumMap<>(AppointmentStatus.class);
        for (AppointmentStatus status : AppointmentStatus.values()) {
            counts.put(status, 0L);
        }
        counts.putAll(store.getAll().stream()
                .collect(Collectors.groupingBy(Appointment::getStatus,
                        () -> new EnumMap<>(AppointmentStatus.class), Collectors.counting())));
        return counts;
    }

    /**
     * Registers a listener (Observer). Adding the same listener twice has no effect.
     *
     * @throws IllegalArgumentException if the listener is null
     */
    public void addAppointmentListener(AppointmentListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener is required");
        }
        listeners.addIfAbsent(listener);
    }

    /** Removes a listener. Safe to call for a listener that is not registered. */
    public void removeAppointmentListener(AppointmentListener listener) {
        listeners.remove(listener);
    }

    /** Removes all listeners. Main owns and closes the reminder service itself. */
    public void shutdown() {
        listeners.clear();
    }

    private Appointment findOrThrow(String appointmentId) throws AppointmentNotFoundException {
        return store.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(
                        "Appointment not found: " + appointmentId));
    }

    /**
     * Calls each listener with a shallow clone, outside the store lock.
     * One failing listener does not stop the others or undo the saved change.
     */
    private void notifyListeners(Appointment appointment,
                                 BiConsumer<AppointmentListener, Appointment> event) {
        for (AppointmentListener listener : listeners) {
            try {
                event.accept(listener, appointment.clone());
            } catch (RuntimeException e) {
                System.err.println("Appointment listener failed: " + e.getMessage());
            }
        }
    }

    private static <T> T requireArgument(T value, String name) {
        if (value == null) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value;
    }
}
