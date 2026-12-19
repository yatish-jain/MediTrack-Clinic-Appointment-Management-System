package org.airtribe.meditrack.entity;

import org.airtribe.meditrack.enums.Specialization;
import org.airtribe.meditrack.exception.InvalidDataException;
import org.airtribe.meditrack.interfaces.Searchable;
import org.airtribe.meditrack.util.Validator;

import java.math.BigDecimal;

/**
 * A doctor with a specialization and consultation fee.
 *
 * <p>Searchable by name and specialization, case-insensitively. The
 * specialization matches both its enum name ({@code EMERGENCY_MEDICINE}) and
 * its spaced form ({@code emergency medicine}).</p>
 */
public class Doctor extends Person implements Searchable {

    private static final long serialVersionUID = 1L;

    private Specialization specialization;
    private BigDecimal consultationFee;

    /**
     * Creates a validated doctor.
     *
     * @param id              unique identifier
     * @param name            full name
     * @param age             age in years (0 to 130)
     * @param phone           phone number
     * @param email           email address
     * @param specialization  required specialization
     * @param consultationFee non-negative fee
     * @throws InvalidDataException if any value is invalid
     */
    public Doctor(String id, String name, int age, String phone, String email,
                  Specialization specialization, BigDecimal consultationFee)
            throws InvalidDataException {
        super(id, name, age, phone, email);
        this.specialization = Validator.requireNonNull(specialization, "Specialization");
        this.consultationFee = Validator.requireNonNegative(consultationFee, "Consultation fee");
    }

    /**
     * Copy constructor. Chains to the main constructor with {@code this(...)}.
     * The fee is an immutable {@link BigDecimal}, so it is safe to share.
     *
     * @param source the doctor to copy; must not be null
     * @throws InvalidDataException if the source is null
     */
    public Doctor(Doctor source) throws InvalidDataException {
        this(Validator.requireNonNull(source, "Source doctor").getId(),
                source.getName(),
                source.getAge(),
                source.getPhone(),
                source.getEmail(),
                source.getSpecialization(),
                source.getConsultationFee());
    }

    /**
     * Returns the specialization.
     *
     * @return the specialization
     */
    public Specialization getSpecialization() {
        return specialization;
    }

    /**
     * Updates the specialization.
     *
     * @param specialization new specialization; must not be null
     * @throws InvalidDataException if null
     */
    public void setSpecialization(Specialization specialization) throws InvalidDataException {
        this.specialization = Validator.requireNonNull(specialization, "Specialization");
    }

    /**
     * Returns the consultation fee.
     *
     * @return the fee
     */
    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    /**
     * Updates the consultation fee.
     *
     * @param consultationFee new fee; must be non-null and non-negative
     * @throws InvalidDataException if null or negative
     */
    public void setConsultationFee(BigDecimal consultationFee) throws InvalidDataException {
        this.consultationFee = Validator.requireNonNegative(consultationFee, "Consultation fee");
    }

    /**
     * Matches the query against the doctor's name and specialization.
     *
     * @param query free-text query
     * @return {@code true} on a case-insensitive match; {@code false} for null/blank
     */
    @Override
    public boolean matches(String query) {
        if (query == null || query.trim().isEmpty()) {
            return false;
        }
        String specializationName = specialization.name();
        return matchesIgnoreCase(getName(), query)
                || matchesIgnoreCase(specializationName, query)
                || matchesIgnoreCase(specializationName.replace('_', ' '), query);
    }

    @Override
    public String toString() {
        return "Doctor{id='" + getId() + '\''
                + ", name='" + getName() + '\''
                + ", age=" + getAge()
                + ", phone='" + getPhone() + '\''
                + ", email='" + getEmail() + '\''
                + ", specialization=" + specialization
                + ", consultationFee=" + consultationFee
                + '}';
    }
}