package org.airtribe.meditrack.enums;


/**
 * Medical specializations a {@code Doctor} can hold.
 *
 * <p>Persist values using {@link #name()}, never {@link #ordinal()}.</p>
 */
public enum Specialization {
    GENERAL_PHYSICIAN,
    CARDIOLOGY,
    DERMATOLOGY,
    NEUROLOGY,
    ORTHOPEDICS,
    PEDIATRICS,
    GYNECOLOGY,
    OPHTHALMOLOGY,
    DENTISTRY,
    PSYCHIATRY,
    EMERGENCY_MEDICINE,
    OTHER
}