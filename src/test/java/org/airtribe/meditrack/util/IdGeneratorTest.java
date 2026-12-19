package org.airtribe.meditrack.util;

import org.airtribe.meditrack.test.TestRunner;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for {@link IdGenerator}. The generator is shared, so tests use their own prefixes. */
class IdGeneratorTest {

    @Test
    void getInstanceReturnsSameObject() {
        assertSame(IdGenerator.getInstance(), IdGenerator.getInstance());
    }

    @Test
    void idsUsePrefixDashNumberAndIncrease() {
        IdGenerator generator = IdGenerator.getInstance();
        String first = generator.generateId("tst");
        String second = generator.generateId("  TST ");
        assertTrue(first.matches("TST-\\d+"), first);
        int a = Integer.parseInt(first.substring(4));
        int b = Integer.parseInt(second.substring(4));
        assertEquals(a + 1, b);
        TestRunner.check("IdGenerator uses PREFIX-number", second.equals("TST-" + b));
    }

    @Test
    void eachPrefixHasItsOwnCounter() {
        IdGenerator generator = IdGenerator.getInstance();
        assertEquals("ZZA-1", generator.generateId("ZZA"));
        assertEquals("ZZB-1", generator.generateId("ZZB"));
        assertEquals("ZZA-2", generator.generateId("ZZA"));
    }

    @Test
    void blankPrefixRejected() {
        assertThrows(IllegalArgumentException.class, () -> IdGenerator.getInstance().generateId(null));
        assertThrows(IllegalArgumentException.class, () -> IdGenerator.getInstance().generateId(" "));
    }
}
