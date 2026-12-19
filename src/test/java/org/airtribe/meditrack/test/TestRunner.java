package org.airtribe.meditrack.test;

/**
 * The single shared check helper for all MediTrack tests.
 *
 * <p>JUnit 5 remains the real test runner. {@code check} records and prints the
 * result and throws {@link AssertionError} on failure so a JUnit test that calls
 * it fails instead of silently passing.</p>
 */
public final class TestRunner {

    private static int passedCount;
    private static int failedCount;

    /** Utility class; not instantiable. */
    private TestRunner() {
        throw new AssertionError("TestRunner cannot be instantiated");
    }

    /**
     * Records a named check.
     *
     * @param name      description of what is being checked
     * @param condition {@code true} if the check passed
     * @throws AssertionError if the condition is false
     */
    public static synchronized void check(String name, boolean condition) {
        String label = (name == null || name.trim().isEmpty()) ? "(unnamed check)" : name;
        if (condition) {
            passedCount++;
            System.out.println("[PASS] " + label);
        } else {
            failedCount++;
            System.out.println("[FAIL] " + label);
            throw new AssertionError("Check failed: " + label);
        }
    }

    /**
     * Returns the number of passed checks since the last reset.
     *
     * @return passed count
     */
    public static synchronized int getPassedCount() {
        return passedCount;
    }

    /**
     * Returns the number of failed checks since the last reset.
     *
     * @return failed count
     */
    public static synchronized int getFailedCount() {
        return failedCount;
    }

    /** Resets both counters. Intended for test isolation only. */
    public static synchronized void reset() {
        passedCount = 0;
        failedCount = 0;
    }
}