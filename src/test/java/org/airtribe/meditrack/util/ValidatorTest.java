package org.airtribe.meditrack.util;

import org.airtribe.meditrack.exception.InvalidDataException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidatorTest {

    // ---- text and id ----------------------------------------------------

    @Test
    void requireTextTrimsAndReturnsValue() throws InvalidDataException {
        assertEquals("Asha", Validator.requireText("  Asha  ", "Name"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    void requireTextRejectsNullEmptyAndBlank(String value) {
        assertThrows(InvalidDataException.class, () -> Validator.requireText(value, "Name"));
    }

    @Test
    void requireIdTrimsAndRejectsBlank() throws InvalidDataException {
        assertEquals("PAT-1", Validator.requireId("  PAT-1 ", "ID"));
        assertThrows(InvalidDataException.class, () -> Validator.requireId(null, "ID"));
        assertThrows(InvalidDataException.class, () -> Validator.requireId("   ", "ID"));
    }

    @Test
    void errorMessageNamesTheField() {
        InvalidDataException error = assertThrows(InvalidDataException.class,
                () -> Validator.requireText(" ", "Phone"));
        assertTrue(error.getMessage().contains("Phone"));
    }

    @Test
    void missingFieldNameFallsBackToGenericLabel() {
        InvalidDataException error = assertThrows(InvalidDataException.class,
                () -> Validator.requireText(null, null));
        assertNotNull(error.getMessage());
        assertTrue(error.getMessage().contains("Value"));
    }

    // ---- integers -------------------------------------------------------

    @Test
    void requireNonNegativeIntAcceptsZeroAndPositive() throws InvalidDataException {
        assertEquals(0, Validator.requireNonNegative(0, "Age"));
        assertEquals(7, Validator.requireNonNegative(7, "Age"));
    }

    @Test
    void requireNonNegativeIntRejectsNegative() {
        assertThrows(InvalidDataException.class, () -> Validator.requireNonNegative(-1, "Age"));
    }

    @Test
    void requirePositiveAcceptsOnlyValuesAboveZero() throws InvalidDataException {
        assertEquals(1, Validator.requirePositive(1, "Count"));
        assertThrows(InvalidDataException.class, () -> Validator.requirePositive(0, "Count"));
        assertThrows(InvalidDataException.class, () -> Validator.requirePositive(-5, "Count"));
    }

    // ---- BigDecimal -----------------------------------------------------

    @Test
    void requireNonNegativeBigDecimalAcceptsZeroAndPositiveAndReturnsSameReference()
            throws InvalidDataException {
        BigDecimal fee = new BigDecimal("12.50");
        assertSame(fee, Validator.requireNonNegative(fee, "Fee"));
        assertSame(BigDecimal.ZERO, Validator.requireNonNegative(BigDecimal.ZERO, "Fee"));
        BigDecimal negativeZero = new BigDecimal("-0.00");
        assertSame(negativeZero, Validator.requireNonNegative(negativeZero, "Fee"));
    }

    @Test
    void requireNonNegativeBigDecimalRejectsNullAndNegative() {
        assertThrows(InvalidDataException.class,
                () -> Validator.requireNonNegative((BigDecimal) null, "Fee"));
        assertThrows(InvalidDataException.class,
                () -> Validator.requireNonNegative(new BigDecimal("-0.01"), "Fee"));
    }

    // ---- generic null check --------------------------------------------

    @Test
    void requireNonNullReturnsTheSameReference() throws InvalidDataException {
        String reference = "value";
        assertSame(reference, Validator.requireNonNull(reference, "Ref"));
    }

    @Test
    void requireNonNullRejectsNull() {
        assertThrows(InvalidDataException.class, () -> Validator.requireNonNull(null, "Ref"));
    }

    // ---- utility class --------------------------------------------------

    @Test
    void validatorCannotBeInstantiatedEvenByReflection() throws Exception {
        Constructor<Validator> constructor = Validator.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        InvocationTargetException error = assertThrows(InvocationTargetException.class,
                () -> constructor.newInstance());
        assertInstanceOf(AssertionError.class, error.getCause());
    }
}