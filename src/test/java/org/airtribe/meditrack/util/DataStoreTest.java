package org.airtribe.meditrack.util;

import org.airtribe.meditrack.test.TestRunner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for {@link DataStore}: consistency of the list and the map, and snapshot behaviour. */
class DataStoreTest {

    /** Small record type so the store can be tested without the entity classes. */
    private static final class Item {
        final String id;
        final String label;

        Item(String id, String label) {
            this.id = id;
            this.label = label;
        }
    }

    private DataStore<Item> store;

    @BeforeEach
    void setUp() {
        store = new DataStore<>(item -> item.id);
    }

    @Test
    void addAndFindById() {
        store.add(new Item("X-1", "first"));
        assertEquals(1, store.size());
        assertEquals("first", store.findById("X-1").get().label);
        TestRunner.check("DataStore add + findById", store.findById("X-1").isPresent());
    }

    @Test
    void addRejectsNullBlankAndDuplicateIds() {
        store.add(new Item("X-1", "first"));
        assertThrows(IllegalArgumentException.class, () -> store.add(null));
        assertThrows(IllegalArgumentException.class, () -> store.add(new Item(" ", "blank")));
        assertThrows(IllegalArgumentException.class, () -> store.add(new Item("X-1", "dup")));
        assertEquals(1, store.size());
    }

    @Test
    void constructorRequiresIdExtractor() {
        assertThrows(IllegalArgumentException.class, () -> new DataStore<Item>(null));
    }

    @Test
    void findByIdReturnsEmptyForNullBlankOrMissing() {
        assertFalse(store.findById(null).isPresent());
        assertFalse(store.findById("  ").isPresent());
        assertFalse(store.findById("NOPE").isPresent());
    }

    @Test
    void updateKeepsPositionAndMapInSync() {
        store.add(new Item("X-1", "a"));
        store.add(new Item("X-2", "b"));
        store.add(new Item("X-3", "c"));
        store.update(new Item("X-2", "b2"));
        assertEquals("b2", store.getAll().get(1).label);
        assertEquals("b2", store.findById("X-2").get().label);
        assertEquals(3, store.size());
    }

    @Test
    void updateMissingIdThrows() {
        assertThrows(NoSuchElementException.class, () -> store.update(new Item("X-9", "z")));
    }

    @Test
    void removeKeepsBothStructuresConsistent() {
        store.add(new Item("X-1", "a"));
        store.add(new Item("X-2", "b"));
        assertTrue(store.remove("X-1"));
        assertFalse(store.remove("X-1"));
        assertFalse(store.remove(null));
        assertFalse(store.findById("X-1").isPresent());
        assertEquals(1, store.size());
        assertEquals("X-2", store.getAll().get(0).id);
    }

    @Test
    void getAllReturnsSnapshot() {
        store.add(new Item("X-1", "a"));
        List<Item> snapshot = store.getAll();
        snapshot.clear();
        assertEquals(1, store.size());
    }

    @Test
    void iteratorUsesSnapshotSoStoreCanChangeWhileLooping() {
        store.add(new Item("X-1", "a"));
        store.add(new Item("X-2", "b"));
        List<String> seen = new ArrayList<>();
        for (Item item : store) {
            seen.add(item.id);
            store.remove(item.id); // would throw ConcurrentModificationException without a snapshot
        }
        assertEquals(List.of("X-1", "X-2"), seen);
        assertTrue(store.isEmpty());
        Iterator<Item> empty = store.iterator();
        assertFalse(empty.hasNext());
        assertThrows(NoSuchElementException.class, empty::next);
    }

    @Test
    void concurrentAddsAreSafe() throws InterruptedException {
        Thread[] threads = new Thread[4];
        for (int t = 0; t < threads.length; t++) {
            final int offset = t * 250;
            threads[t] = new Thread(() -> {
                for (int i = 0; i < 250; i++) {
                    store.add(new Item("T-" + (offset + i), "x"));
                }
            });
            threads[t].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        assertEquals(1000, store.size());
        assertEquals(1000, store.getAll().size());
    }
}
