package org.airtribe.meditrack;

import org.airtribe.meditrack.exception.InvalidDataException;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BasicsDemoTest {

    @Test
    void narrowToByteWrapsValuesOutsideTheByteRange() {
        assertEquals(127, BasicsDemo.narrowToByte(127));
        assertEquals(-128, BasicsDemo.narrowToByte(128));
        assertEquals(-126, BasicsDemo.narrowToByte(130));
        assertEquals(127, BasicsDemo.narrowToByte(-129));
        assertEquals(44, BasicsDemo.narrowToByte(300));
    }

    @Test
    void staticCounterIsSharedWhileInstanceNumbersDiffer() {
        int before = BasicsDemo.getInstancesCreated();
        BasicsDemo first = new BasicsDemo();
        BasicsDemo second = new BasicsDemo();

        assertEquals(before + 2, BasicsDemo.getInstancesCreated());
        assertEquals(first.getInstanceNumber() + 1, second.getInstanceNumber());
        assertNotEquals(first.getInstanceNumber(), second.getInstanceNumber());
        assertEquals(second.getInstanceNumber(), BasicsDemo.getInstancesCreated());
    }

    @Test
    void staticBlockRunsOnceWhileInstanceBlockRunsPerObject() {
        new BasicsDemo();
        List<String> log = BasicsDemo.getInitializationLog();

        assertTrue(log.get(0).startsWith("static block"));
        assertEquals(1, log.stream().filter(entry -> entry.startsWith("static block")).count());
        long instanceBlocks = log.stream().filter(entry -> entry.startsWith("instance initializer")).count();
        long constructors = log.stream().filter(entry -> entry.startsWith("constructor body")).count();
        assertEquals(constructors, instanceBlocks);
        assertTrue(constructors >= 1);
    }

    @Test
    void initializationLogIsAnUnmodifiableSnapshot() {
        List<String> log = BasicsDemo.getInitializationLog();
        assertThrows(UnsupportedOperationException.class, () -> log.add("tamper"));
    }

    @Test
    void demoTitleIsSetByTheStaticBlock() {
        assertEquals("MediTrack Java Basics Demo", BasicsDemo.DEMO_TITLE);
    }

    @Test
    void runAllCompletesAndPrintsEverySection() throws InvalidDataException {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            BasicsDemo.runAll();
        } finally {
            System.setOut(original);
        }
        String output = buffer.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains("=== 1. Access modifiers ==="));
        assertTrue(output.contains("=== 2. Primitive types ==="));
        assertTrue(output.contains("=== 3. Type casting ==="));
        assertTrue(output.contains("Downcast to Doctor fails at runtime: ClassCastException"));
        assertTrue(output.contains("=== 4. Static versus instance variables ==="));
        assertTrue(output.contains("=== 5. Initialization order ==="));
    }
}