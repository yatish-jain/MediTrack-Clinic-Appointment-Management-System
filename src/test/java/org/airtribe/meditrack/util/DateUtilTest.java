package org.airtribe.meditrack.util;

import org.airtribe.meditrack.exception.InvalidDataException;
import org.airtribe.meditrack.test.TestRunner;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for {@link DateUtil}. */
class DateUtilTest {

    @Test
    void parseAndFormatDate() throws InvalidDataException {
        LocalDate date = DateUtil.parseDate("2026-12-25");
        assertEquals(LocalDate.of(2026, 12, 25), date);
        assertEquals("2026-12-25", DateUtil.formatDate(date));
    }

    @Test
    void parseAndFormatDateTime() throws InvalidDataException {
        LocalDateTime value = DateUtil.parseDateTime(" 2026-12-25 10:30 ");
        assertEquals(LocalDateTime.of(2026, 12, 25, 10, 30), value);
        assertEquals("2026-12-25 10:30", DateUtil.formatDateTime(value));
    }

    @Test
    void invalidInputThrowsWithOriginalCause() {
        InvalidDataException e = assertThrows(InvalidDataException.class,
                () -> DateUtil.parseDate("25/12/2026"));
        assertNotNull(e.getCause(), "exception chaining keeps the parse error");
        TestRunner.check("DateUtil chains the original cause", e.getCause() != null);
        assertThrows(InvalidDataException.class, () -> DateUtil.parseDateTime("2026-12-25"));
        assertThrows(InvalidDataException.class, () -> DateUtil.parseDate(null));
        assertThrows(InvalidDataException.class, () -> DateUtil.formatDate(null));
        assertThrows(InvalidDataException.class, () -> DateUtil.formatDateTime(null));
    }

    @Test
    void impossibleDatesAreRejected() {
        assertFalse(DateUtil.isValidDate("2026-02-30"));
        assertFalse(DateUtil.isValidDate("2026-13-01"));
    }

    @Test
    void isValidDateNeverThrows() {
        assertTrue(DateUtil.isValidDate("2028-02-29"));
        assertFalse(DateUtil.isValidDate(null));
        assertFalse(DateUtil.isValidDate("hello"));
    }
}
