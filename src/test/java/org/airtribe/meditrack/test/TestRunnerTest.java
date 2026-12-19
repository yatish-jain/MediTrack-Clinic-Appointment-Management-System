package org.airtribe.meditrack.test;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TestRunnerTest {

    @BeforeEach
    void setUp() {
        TestRunner.reset();
    }

    @AfterEach
    void tearDown() {
        TestRunner.reset();
    }

    @Test
    void passingCheckIncrementsPassedCount() {
        assertDoesNotThrow(() -> TestRunner.check("always true", true));
        assertEquals(1, TestRunner.getPassedCount());
        assertEquals(0, TestRunner.getFailedCount());
    }

    @Test
    void failingCheckIncrementsFailedCountAndThrowsAssertionError() {
        AssertionError error = assertThrows(AssertionError.class,
                () -> TestRunner.check("always false", false));
        assertTrue(error.getMessage().contains("always false"));
        assertEquals(0, TestRunner.getPassedCount());
        assertEquals(1, TestRunner.getFailedCount());
    }

    @Test
    void resetClearsBothCounters() {
        TestRunner.check("one", true);
        assertThrows(AssertionError.class, () -> TestRunner.check("two", false));
        TestRunner.reset();
        assertEquals(0, TestRunner.getPassedCount());
        assertEquals(0, TestRunner.getFailedCount());
    }

    @Test
    void printsPassAndFailLines() {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            TestRunner.check("alpha", true);
            assertThrows(AssertionError.class, () -> TestRunner.check("beta", false));
            TestRunner.check(null, true);
        } finally {
            System.setOut(original);
        }
        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("[PASS] alpha"));
        assertTrue(output.contains("[FAIL] beta"));
        assertTrue(output.contains("[PASS] (unnamed check)"));
    }
}