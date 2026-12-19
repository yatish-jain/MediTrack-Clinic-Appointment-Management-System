package org.airtribe.meditrack.entity;

import org.airtribe.meditrack.enums.Specialization;
import org.airtribe.meditrack.exception.InvalidDataException;
import org.airtribe.meditrack.interfaces.Searchable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DoctorTest {

    private static final String PHONE = "+91 91234 56789";
    private static final String EMAIL = "ravi@clinic.com";
    private static final BigDecimal FEE = new BigDecimal("500.00");

    private static Doctor cardiologist() throws InvalidDataException {
        return new Doctor("DOC-1", "Dr. Ravi Kumar", 45, PHONE, EMAIL, Specialization.CARDIOLOGY, FEE);
    }

    private static Doctor generalPhysician() throws InvalidDataException {
        return new Doctor("DOC-2", "Dr. Meera Shah", 38, PHONE, "meera@clinic.com",
                Specialization.GENERAL_PHYSICIAN, new BigDecimal("300.00"));
    }

    // ---- construction ---------------------------------------------------

    @Test
    void constructorStoresValues() throws InvalidDataException {
        Doctor doctor = cardiologist();
        assertEquals("DOC-1", doctor.getId());
        assertEquals("Dr. Ravi Kumar", doctor.getName());
        assertEquals(45, doctor.getAge());
        assertEquals(Specialization.CARDIOLOGY, doctor.getSpecialization());
        assertSame(FEE, doctor.getConsultationFee());
    }

    @Test
    void rejectsNullSpecialization() {
        assertThrows(InvalidDataException.class,
                () -> new Doctor("DOC-1", "Dr. Ravi Kumar", 45, PHONE, EMAIL, null, FEE));
    }

    @Test
    void rejectsNullOrNegativeFee() {
        assertThrows(InvalidDataException.class,
                () -> new Doctor("DOC-1", "Dr. Ravi Kumar", 45, PHONE, EMAIL,
                        Specialization.CARDIOLOGY, null));
        assertThrows(InvalidDataException.class,
                () -> new Doctor("DOC-1", "Dr. Ravi Kumar", 45, PHONE, EMAIL,
                        Specialization.CARDIOLOGY, new BigDecimal("-1.00")));
    }

    @Test
    void acceptsZeroFee() throws InvalidDataException {
        Doctor doctor = new Doctor("DOC-3", "Dr. Free", 50, PHONE, EMAIL,
                Specialization.OTHER, BigDecimal.ZERO);
        assertEquals(0, doctor.getConsultationFee().signum());
    }

    @Test
    void inheritsPersonValidation() {
        assertThrows(InvalidDataException.class,
                () -> new Doctor("DOC-1", "Dr. Ravi Kumar", 131, PHONE, EMAIL,
                        Specialization.CARDIOLOGY, FEE));
        assertThrows(InvalidDataException.class,
                () -> new Doctor("DOC-1", " ", 45, PHONE, EMAIL, Specialization.CARDIOLOGY, FEE));
    }

    // ---- setters --------------------------------------------------------

    @Test
    void settersUpdateValidValues() throws InvalidDataException {
        Doctor doctor = cardiologist();
        doctor.setSpecialization(Specialization.NEUROLOGY);
        doctor.setConsultationFee(new BigDecimal("750.00"));
        assertEquals(Specialization.NEUROLOGY, doctor.getSpecialization());
        assertEquals(0, new BigDecimal("750.00").compareTo(doctor.getConsultationFee()));
    }

    @Test
    void invalidSettersThrowAndLeaveStateUnchanged() throws InvalidDataException {
        Doctor doctor = cardiologist();
        assertThrows(InvalidDataException.class, () -> doctor.setSpecialization(null));
        assertThrows(InvalidDataException.class, () -> doctor.setConsultationFee(null));
        assertThrows(InvalidDataException.class,
                () -> doctor.setConsultationFee(new BigDecimal("-0.01")));
        assertEquals(Specialization.CARDIOLOGY, doctor.getSpecialization());
        assertSame(FEE, doctor.getConsultationFee());
    }

    // ---- Searchable -----------------------------------------------------

    @Test
    void doctorIsSearchable() throws InvalidDataException {
        assertTrue(cardiologist() instanceof Searchable);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ravi", "RAVI", "  Ravi  ", "kumar", "Dr.", "cardio", "CARDIOLOGY", "cardiology"})
    void matchesNameAndSpecializationCaseInsensitively(String query) throws InvalidDataException {
        assertTrue(cardiologist().matches(query), "should match: " + query);
    }

    @ParameterizedTest
    @ValueSource(strings = {"general physician", "GENERAL PHYS", "general_physician", "physician"})
    void matchesSpecializationInSpacedAndEnumForm(String query) throws InvalidDataException {
        assertTrue(generalPhysician().matches(query), "should match: " + query);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void blankOrNullQueryNeverMatches(String query) throws InvalidDataException {
        assertFalse(cardiologist().matches(query));
    }

    @ParameterizedTest
    @ValueSource(strings = {"xyz", "neuro", "meera"})
    void unrelatedQueryDoesNotMatch(String query) throws InvalidDataException {
        assertFalse(cardiologist().matches(query));
    }

    // ---- copy constructor and object methods ---------------------------

    @Test
    void copyConstructorCreatesEqualDistinctDoctor() throws InvalidDataException {
        Doctor original = cardiologist();
        Doctor copy = new Doctor(original);
        assertNotSame(original, copy);
        assertEquals(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getAge(), copy.getAge());
        assertEquals(original.getPhone(), copy.getPhone());
        assertEquals(original.getEmail(), copy.getEmail());
        assertEquals(original.getSpecialization(), copy.getSpecialization());
        assertEquals(0, original.getConsultationFee().compareTo(copy.getConsultationFee()));
    }

    @Test
    void copyIsIndependentWhenModified() throws InvalidDataException {
        Doctor original = cardiologist();
        Doctor copy = new Doctor(original);
        copy.setSpecialization(Specialization.DENTISTRY);
        copy.setName("Dr. Someone Else");
        assertEquals(Specialization.CARDIOLOGY, original.getSpecialization());
        assertEquals("Dr. Ravi Kumar", original.getName());
    }

    @Test
    void copyConstructorRejectsNullSource() {
        assertThrows(InvalidDataException.class, () -> new Doctor((Doctor) null));
    }

    @Test
    void equalityUsesIdAndHashCodeIsConsistent() throws InvalidDataException {
        Doctor first = cardiologist();
        Doctor sameId = new Doctor("DOC-1", "Other Name", 60, "555-0000", "other@clinic.com",
                Specialization.DENTISTRY, BigDecimal.TEN);
        assertEquals(first, sameId);
        assertEquals(first.hashCode(), sameId.hashCode());
        assertFalse(first.equals(generalPhysician()));
    }

    @Test
    void toStringContainsSpecializationAndFee() throws InvalidDataException {
        String text = cardiologist().toString();
        assertTrue(text.contains("Doctor"));
        assertTrue(text.contains("DOC-1"));
        assertTrue(text.contains("CARDIOLOGY"));
        assertTrue(text.contains("500.00"));
    }
}