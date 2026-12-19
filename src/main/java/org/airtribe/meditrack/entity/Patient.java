package org.airtribe.meditrack.entity;

import org.airtribe.meditrack.exception.InvalidDataException;
import org.airtribe.meditrack.util.Validator;

/**
 * A patient. Adds no fields beyond {@link Person} in the MVP.
 *
 * <p>All fields are immutable values (String, int), so {@link #clone()} and
 * {@link #deepCopy()} produce equivalent field-wise copies. The shallow versus
 * deep distinction becomes observable on {@link Appointment}, which holds
 * references to a Patient and a Doctor.</p>
 */
public class Patient extends Person implements Cloneable {

    private static final long serialVersionUID = 1L;

    /**
     * Creates a validated patient.
     *
     * @param id    unique identifier
     * @param name  full name
     * @param age   age in years (0 to 130)
     * @param phone phone number
     * @param email email address
     * @throws InvalidDataException if any value is invalid
     */
    public Patient(String id, String name, int age, String phone, String email)
            throws InvalidDataException {
        super(id, name, age, phone, email);
    }

    /**
     * Copy constructor. Chains to the main constructor with {@code this(...)}.
     *
     * @param source the patient to copy; must not be null
     * @throws InvalidDataException if the source is null
     */
    public Patient(Patient source) throws InvalidDataException {
        this(Validator.requireNonNull(source, "Source patient").getId(),
                source.getName(),
                source.getAge(),
                source.getPhone(),
                source.getEmail());
    }

    /**
     * Shallow copy: a new Patient with the same ID and values.
     *
     * @return a distinct Patient equal to this one
     */
    @Override
    public Patient clone() {
        try {
            return (Patient) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new IllegalStateException("Patient implements Cloneable; clone must not fail", e);
        }
    }

    /**
     * Deep copy: a new Patient built through the copy constructor.
     *
     * @return a distinct Patient with the same ID and values
     */
    public Patient deepCopy() {
        try {
            return new Patient(this);
        } catch (InvalidDataException e) {
            throw new IllegalStateException("Copying a valid Patient must not fail", e);
        }
    }
}