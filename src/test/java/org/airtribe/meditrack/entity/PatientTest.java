package org.airtribe.meditrack.entity;

import org.airtribe.meditrack.enums.Specialization;
import org.airtribe.meditrack.exception.InvalidDataException;
import org.airtribe.meditrack.test.TestRunner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests Patient and the shared validation rules inherited from Person and MedicalEntity. */
class PatientTest {

    private static final String PHONE = "+91 98765 43210";
    private static final String EMAIL = "asha@example.com";

    private static Patient patient() throws InvalidDataException {
        return new Patient("PAT-1", "Asha Verma", 34, PHONE, EMAIL);
    }

    // ---- construction ---------------------------------------------------

    @Test
    void constructorStoresValidatedValues() throws InvalidDataException {
        Patient patient = patient();
        assertEquals("PAT-1", patient.getId());
        assertEquals("Asha Verma", patient.getName());
        assertEquals(34, patient.getAge());
        assertEquals(PHONE, patient.getPhone());
        assertEquals(EMAIL, patient.getEmail());
    }

    @Test
    void constructorTrimsTextValues() throws InvalidDataException {
        Patient patient = new Patient("  PAT-9  ", "  Asha Verma ", 34, " +91 98765 43210 ", " asha@example.com ");
        assertEquals("PAT-9", patient.getId());
        assertEquals("Asha Verma", patient.getName());
        assertEquals("+91 98765 43210", patient.getPhone());
        assertEquals("asha@example.com", patient.getEmail());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void rejectsBlankId(String id) {
        assertThrows(InvalidDataException.class, () -> new Patient(id, "Asha Verma", 34, PHONE, EMAIL));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void rejectsBlankName(String name) {
        assertThrows(InvalidDataException.class, () -> new Patient("PAT-1", name, 34, PHONE, EMAIL));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 65, 130})
    void acceptsAgesInRange(int age) throws InvalidDataException {
        assertEquals(age, new Patient("PAT-1", "Asha Verma", age, PHONE, EMAIL).getAge());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 131, 1000, Integer.MAX_VALUE, Integer.MIN_VALUE})
    void rejectsAgesOutOfRange(int age) {
        assertThrows(InvalidDataException.class, () -> new Patient("PAT-1", "Asha Verma", age, PHONE, EMAIL));
    }

    @ParameterizedTest
    @ValueSource(strings = {"+91 98765 43210", "(022) 2345-6789", "555.123.4567", "9876543210"})
    void acceptsCommonPhoneFormats(String phone) throws InvalidDataException {
        assertEquals(phone, new Patient("PAT-1", "Asha Verma", 34, phone, EMAIL).getPhone());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "abc", "---", "()", "...", "+", "++123", "12+34", "98765x43210"})
    void rejectsInvalidPhones(String phone) {
        assertThrows(InvalidDataException.class, () -> new Patient("PAT-1", "Asha Verma", 34, phone, EMAIL));
    }

    @ParameterizedTest
    @ValueSource(strings = {"asha@example.com", "a.b+c@mail.example.co.in"})
    void acceptsBasicValidEmails(String email) throws InvalidDataException {
        assertEquals(email, new Patient("PAT-1", "Asha Verma", 34, PHONE, email).getEmail());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "plainaddress", "@example.com", "user@", "user@example",
            "user@@example.com", "user@.com", "user@example.", "us er@example.com"})
    void rejectsInvalidEmails(String email) {
        assertThrows(InvalidDataException.class, () -> new Patient("PAT-1", "Asha Verma", 34, PHONE, email));
    }

    // ---- setters --------------------------------------------------------

    @Test
    void settersUpdateValidValues() throws InvalidDataException {
        Patient patient = patient();
        patient.setName("Asha V. Verma");
        patient.setAge(35);
        patient.setPhone("555-1234");
        patient.setEmail("new@example.org");
        assertEquals("Asha V. Verma", patient.getName());
        assertEquals(35, patient.getAge());
        assertEquals("555-1234", patient.getPhone());
        assertEquals("new@example.org", patient.getEmail());
    }

    @Test
    void invalidSetterCallsThrowAndLeaveStateUnchanged() throws InvalidDataException {
        Patient patient = patient();
        assertThrows(InvalidDataException.class, () -> patient.setName("  "));
        assertThrows(InvalidDataException.class, () -> patient.setAge(131));
        assertThrows(InvalidDataException.class, () -> patient.setAge(-1));
        assertThrows(InvalidDataException.class, () -> patient.setPhone("abc"));
        assertThrows(InvalidDataException.class, () -> patient.setEmail("not-an-email"));
        assertEquals("Asha Verma", patient.getName());
        assertEquals(34, patient.getAge());
        assertEquals(PHONE, patient.getPhone());
        assertEquals(EMAIL, patient.getEmail());
    }

    // ---- equals / hashCode / toString ----------------------------------

    @Test
    void equalityDependsOnClassAndIdOnly() throws InvalidDataException {
        Patient original = patient();
        Patient sameId = new Patient("PAT-1", "Someone Else", 50, "555-0000", "else@example.com");
        Patient otherId = new Patient("PAT-2", "Asha Verma", 34, PHONE, EMAIL);

        assertEquals(original, original);
        assertEquals(original, sameId);
        assertEquals(sameId, original);
        assertEquals(original.hashCode(), sameId.hashCode());
        assertNotEquals(original, otherId);
        assertNotEquals(original, null);
        assertNotEquals(original, "PAT-1");
    }

    @Test
    void patientAndDoctorWithTheSameIdAreNotEqual() throws InvalidDataException {
        Patient patient = patient();
        Doctor doctor = new Doctor("PAT-1", "Dr. Ravi Kumar", 45, PHONE, "ravi@clinic.com",
                Specialization.CARDIOLOGY, new BigDecimal("500.00"));
        assertNotEquals(patient, doctor);
        assertNotEquals(doctor, patient);
    }

    @Test
    void equalPatientsCollapseInHashSet() throws InvalidDataException {
        Set<Patient> set = new HashSet<>();
        set.add(patient());
        set.add(new Patient("PAT-1", "Other Name", 20, "555-0000", "other@example.com"));
        assertEquals(1, set.size());
    }

    @Test
    void toStringContainsKeyFields() throws InvalidDataException {
        String text = patient().toString();
        assertTrue(text.contains("Patient"));
        assertTrue(text.contains("PAT-1"));
        assertTrue(text.contains("Asha Verma"));
    }

    // ---- copy behaviour -------------------------------------------------

    @Test
    void copyConstructorCreatesEqualDistinctObject() throws InvalidDataException {
        Patient original = patient();
        Patient copy = new Patient(original);
        assertNotSame(original, copy);
        assertEquals(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getAge(), copy.getAge());
        assertEquals(original.getPhone(), copy.getPhone());
        assertEquals(original.getEmail(), copy.getEmail());
    }

    @Test
    void copyConstructorRejectsNullSource() {
        assertThrows(InvalidDataException.class, () -> new Patient((Patient) null));
    }

    @Test
    void cloneAndDeepCopyReturnDistinctObjectsWithSameIdAndValues() throws InvalidDataException {
        Patient original = patient();
        Patient shallow = original.clone();
        Patient deep = original.deepCopy();

        for (Patient copy : new Patient[]{shallow, deep}) {
            assertNotSame(original, copy);
            assertEquals(original, copy);
            assertEquals("PAT-1", copy.getId());
            assertEquals("Asha Verma", copy.getName());
            assertEquals(34, copy.getAge());
            assertEquals(PHONE, copy.getPhone());
            assertEquals(EMAIL, copy.getEmail());
        }
    }

    @Test
    void copiesAreIndependentOfTheOriginalAfterModification() throws InvalidDataException {
        Patient original = patient();
        Patient shallow = original.clone();
        Patient deep = original.deepCopy();

        shallow.setName("Changed In Clone");
        deep.setAge(99);

        assertEquals("Asha Verma", original.getName());
        assertEquals(34, original.getAge());
        TestRunner.check("Patient clone is independent of the original",
                !"Changed In Clone".equals(original.getName()));
        TestRunner.check("Patient deepCopy is independent of the original", original.getAge() == 34);
    }

    @Test
    void assigningAReferenceIsNotCloning() throws InvalidDataException {
        Patient original = patient();
        Patient alias = original;
        alias.setName("Renamed Via Alias");
        assertEquals("Renamed Via Alias", original.getName());
        assertEquals(original, alias);
    }
}