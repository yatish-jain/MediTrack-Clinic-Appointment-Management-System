package org.airtribe.meditrack.entity;

import org.airtribe.meditrack.exception.InvalidDataException;
import org.airtribe.meditrack.util.Validator;

import java.io.Serializable;

/**
 * Root of the entity hierarchy. Owns the immutable identifier.
 *
 * <p>Two entities are equal only if they have the same concrete runtime class
 * and equal IDs.</p>
 */
public abstract class MedicalEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;

    /**
     * Creates an entity with a validated, trimmed ID.
     *
     * @param id the unique identifier; must not be null or blank
     * @throws InvalidDataException if the ID is null or blank
     */
    protected MedicalEntity(String id) throws InvalidDataException {
        this.id = Validator.requireId(id, "ID");
    }

    /**
     * Returns the immutable identifier.
     *
     * @return the ID
     */
    public final String getId() {
        return id;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        return id.equals(((MedicalEntity) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id='" + id + "'}";
    }
}