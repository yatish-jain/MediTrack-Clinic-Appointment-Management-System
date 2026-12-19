package org.airtribe.meditrack.entity;

import org.airtribe.meditrack.enums.AppointmentStatus;
import org.airtribe.meditrack.exception.InvalidDataException;
import org.airtribe.meditrack.util.Validator;

import java.time.LocalDateTime;

/**
 * A scheduled visit between a {@link Patient} and a {@link Doctor}.
 *
 * <p>Status transitions:</p>
 * <ul>
 *   <li>New appointments start as {@code BOOKED}.</li>
 *   <li>{@code BOOKED} to {@code CONFIRMED} or {@code CANCELLED}.</li>
 *   <li>{@code CONFIRMED} to {@code CANCELLED} or {@code COMPLETED}.</li>
 *   <li>{@code CANCELLED} and {@code COMPLETED} are terminal.</li>
 *   <li>Setting the current status again is a no-op.</li>
 *   <li>Any other transition throws {@link IllegalStateException}.</li>
 * </ul>
 *
 * <p>Copy semantics:</p>
 * <ul>
 *   <li>{@link #clone()} is shallow: a new Appointment sharing the same Patient
 *       and Doctor references.</li>
 *   <li>{@link #deepCopy()} (and the copy constructor) creates new Patient and
 *       Doctor copies.</li>
 * </ul>
 *
 * <p>Patient and Doctor are shared identity-bearing records. Getters return the
 * references themselves, so callers must not mutate them through
 * appointment-specific code.</p>
 */
public class Appointment extends MedicalEntity implements Cloneable {

    private static final long serialVersionUID = 1L;

    private final Patient patient;
    private final Doctor doctor;
    private LocalDateTime appointmentDateTime;
    private String reason;
    private AppointmentStatus status;

    /**
     * Creates a new appointment in the {@code BOOKED} state.
     *
     * @param id                  unique identifier
     * @param patient             the patient; required
     * @param doctor              the doctor; required
     * @param appointmentDateTime when the visit takes place; required
     * @param reason              reason for the visit; required
     * @throws InvalidDataException if any value is null or blank
     */
    public Appointment(String id, Patient patient, Doctor doctor,
                       LocalDateTime appointmentDateTime, String reason)
            throws InvalidDataException {
        this(id, patient, doctor, appointmentDateTime, reason, AppointmentStatus.BOOKED);
    }

    /**
     * Copy constructor performing a deep copy: the new appointment gets its own
     * Patient and Doctor copies and preserves ID, status, date/time and reason.
     *
     * @param source the appointment to copy; must not be null
     * @throws InvalidDataException if the source is null
     */
    public Appointment(Appointment source) throws InvalidDataException {
        this(Validator.requireNonNull(source, "Source appointment").getId(),
                new Patient(source.getPatient()),
                new Doctor(source.getDoctor()),
                source.getAppointmentDateTime(),
                source.getReason(),
                source.getStatus());
    }

    /** Single validating constructor that every other construction path chains to. */
    private Appointment(String id, Patient patient, Doctor doctor,
                        LocalDateTime appointmentDateTime, String reason,
                        AppointmentStatus status) throws InvalidDataException {
        super(id);
        this.patient = Validator.requireNonNull(patient, "Patient");
        this.doctor = Validator.requireNonNull(doctor, "Doctor");
        this.appointmentDateTime = Validator.requireNonNull(appointmentDateTime, "Appointment date/time");
        this.reason = Validator.requireText(reason, "Reason");
        this.status = Validator.requireNonNull(status, "Status");
    }

    /**
     * Rebuilds an appointment from stored data with the given status, without
     * simulating transitions. Intended for persistence only.
     *
     * @param id       unique identifier
     * @param patient  the patient; required
     * @param doctor   the doctor; required
     * @param dateTime when the visit takes place; required
     * @param reason   reason for the visit; required
     * @param status   the stored status; required
     * @return the restored appointment
     * @throws InvalidDataException if any value is null or blank
     */
    public static Appointment restore(String id, Patient patient, Doctor doctor,
                                      LocalDateTime dateTime, String reason,
                                      AppointmentStatus status)
            throws InvalidDataException {
        return new Appointment(id, patient, doctor, dateTime, reason, status);
    }

    /**
     * Returns the patient reference (not a copy).
     *
     * @return the patient
     */
    public Patient getPatient() {
        return patient;
    }

    /**
     * Returns the doctor reference (not a copy).
     *
     * @return the doctor
     */
    public Doctor getDoctor() {
        return doctor;
    }

    /**
     * Returns the scheduled date and time.
     *
     * @return the date and time
     */
    public LocalDateTime getAppointmentDateTime() {
        return appointmentDateTime;
    }

    /**
     * Reschedules the appointment.
     *
     * @param value new date and time; must not be null
     * @throws InvalidDataException if null
     */
    public void setAppointmentDateTime(LocalDateTime value) throws InvalidDataException {
        this.appointmentDateTime = Validator.requireNonNull(value, "Appointment date/time");
    }

    /**
     * Returns the reason for the visit.
     *
     * @return the reason
     */
    public String getReason() {
        return reason;
    }

    /**
     * Updates the reason for the visit.
     *
     * @param reason new reason; must not be null or blank
     * @throws InvalidDataException if null or blank
     */
    public void setReason(String reason) throws InvalidDataException {
        this.reason = Validator.requireText(reason, "Reason");
    }

    /**
     * Returns the current status.
     *
     * @return the status
     */
    public AppointmentStatus getStatus() {
        return status;
    }

    /**
     * Changes the status following the allowed transition table.
     *
     * @param status the new status; must not be null
     * @throws InvalidDataException  if the status is null
     * @throws IllegalStateException if the transition is not allowed
     */
    public void setStatus(AppointmentStatus status) throws InvalidDataException {
        changeStatus(Validator.requireNonNull(status, "Status"));
    }

    /**
     * Confirms the appointment ({@code BOOKED} to {@code CONFIRMED}).
     * Confirming an already confirmed appointment does nothing.
     *
     * @throws IllegalStateException if the appointment is cancelled or completed
     */
    public void confirm() {
        changeStatus(AppointmentStatus.CONFIRMED);
    }

    /**
     * Cancels the appointment. Cancelling an already cancelled appointment does
     * nothing.
     *
     * @throws IllegalStateException if the appointment is completed
     */
    public void cancel() {
        changeStatus(AppointmentStatus.CANCELLED);
    }

    /**
     * Shallow copy: a new Appointment that shares the same Patient and Doctor
     * references and keeps the same ID, status, date/time and reason.
     *
     * @return a distinct appointment equal to this one
     */
    @Override
    public Appointment clone() {
        try {
            return (Appointment) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new IllegalStateException("Appointment implements Cloneable; clone must not fail", e);
        }
    }

    /**
     * Deep copy: a new Appointment with its own Patient and Doctor copies.
     *
     * @return a distinct appointment whose Patient and Doctor are also distinct
     */
    public Appointment deepCopy() {
        try {
            return new Appointment(this);
        } catch (InvalidDataException e) {
            throw new IllegalStateException("Copying a valid Appointment must not fail", e);
        }
    }

    @Override
    public String toString() {
        return "Appointment{id='" + getId() + '\''
                + ", patientId='" + patient.getId() + '\''
                + ", doctorId='" + doctor.getId() + '\''
                + ", dateTime=" + appointmentDateTime
                + ", reason='" + reason + '\''
                + ", status=" + status
                + '}';
    }

    private void changeStatus(AppointmentStatus target) {
        if (target == status) {
            return;
        }
        if (!isAllowedTransition(status, target)) {
            throw new IllegalStateException("Illegal status transition " + status + " -> " + target
                    + " for appointment " + getId());
        }
        this.status = target;
    }

    private static boolean isAllowedTransition(AppointmentStatus from, AppointmentStatus to) {
        switch (from) {
            case BOOKED:
                return to == AppointmentStatus.CONFIRMED || to == AppointmentStatus.CANCELLED;
            case CONFIRMED:
                return to == AppointmentStatus.CANCELLED || to == AppointmentStatus.COMPLETED;
            default:
                return false;
        }
    }
}