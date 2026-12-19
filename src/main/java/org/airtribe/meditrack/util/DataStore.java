package org.airtribe.meditrack.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;

/**
 * Generic, thread-safe in-memory store shared by the MediTrack services.
 * <p>
 * Records are kept in an {@link ArrayList} to preserve insertion order and in a
 * {@link HashMap} keyed by ID for fast lookup. Both structures are always updated
 * together inside {@code synchronized} methods, so they never go out of step.
 * The store never creates or changes IDs: it reads them through the
 * {@code idExtractor} supplied at construction time.
 *
 * @param <T> the record type, for example {@code Patient}, {@code Doctor} or {@code Appointment}
 */
public class DataStore<T> implements Iterable<T> {

    private final List<T> records = new ArrayList<>();
    private final Map<String, T> recordsById = new HashMap<>();
    private final Function<T, String> idExtractor;

    /**
     * Creates an empty store.
     *
     * @param idExtractor function that returns the ID of a record, e.g. {@code Patient::getId}
     * @throws IllegalArgumentException if {@code idExtractor} is null
     */
    public DataStore(Function<T, String> idExtractor) {
        if (idExtractor == null) {
            throw new IllegalArgumentException("idExtractor is required");
        }
        this.idExtractor = idExtractor;
    }

    /**
     * Adds a new record.
     *
     * @param entity the record to add
     * @throws IllegalArgumentException if the record is null, its ID is blank, or the ID already exists
     */
    public synchronized void add(T entity) {
        String id = idOf(entity);
        if (recordsById.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate ID: " + id);
        }
        records.add(entity);
        recordsById.put(id, entity);
    }

    /**
     * Replaces an existing record with the same ID, keeping its position in the list.
     *
     * @param entity the new version of the record
     * @throws IllegalArgumentException if the record is null or its ID is blank
     * @throws NoSuchElementException   if no record with that ID exists
     */
    public synchronized void update(T entity) {
        String id = idOf(entity);
        T existing = recordsById.get(id);
        if (existing == null) {
            throw new NoSuchElementException("No record with ID: " + id);
        }
        int position = indexOfSameInstance(existing);
        records.set(position, entity);
        recordsById.put(id, entity);
    }

    /**
     * Removes the record with the given ID.
     *
     * @param id the ID to remove
     * @return true if a record was removed, false if none existed
     */
    public synchronized boolean remove(String id) {
        if (isBlank(id)) {
            return false;
        }
        T removed = recordsById.remove(id.trim());
        if (removed == null) {
            return false;
        }
        // Remove by identity with an Iterator (safe removal while iterating)
        Iterator<T> iterator = records.iterator();
        while (iterator.hasNext()) {
            if (iterator.next() == removed) {
                iterator.remove();
                break;
            }
        }
        return true;
    }

    /**
     * Looks up a record by ID.
     *
     * @param id the ID to find
     * @return the record, or {@link Optional#empty()} for a null, blank or unknown ID
     */
    public synchronized Optional<T> findById(String id) {
        if (isBlank(id)) {
            return Optional.empty();
        }
        return Optional.ofNullable(recordsById.get(id.trim()));
    }

    /**
     * Returns a snapshot of all records in insertion order.
     * Changing the returned list does not change the store.
     *
     * @return a new list containing every record
     */
    public synchronized List<T> getAll() {
        return new ArrayList<>(records);
    }

    /** @return the number of records */
    public synchronized int size() {
        return records.size();
    }

    /** @return true if the store holds no records */
    public synchronized boolean isEmpty() {
        return records.isEmpty();
    }

    /**
     * Iterates over a snapshot, so the store can be changed safely while a caller loops.
     *
     * @return an iterator over a copy of the current records
     */
    @Override
    public synchronized Iterator<T> iterator() {
        return new SnapshotIterator<>(new ArrayList<>(records));
    }

    private String idOf(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Record cannot be null");
        }
        String id = idExtractor.apply(entity);
        if (isBlank(id)) {
            throw new IllegalArgumentException("Record ID cannot be blank");
        }
        return id.trim();
    }

    private int indexOfSameInstance(T target) {
        for (int i = 0; i < records.size(); i++) {
            if (records.get(i) == target) {
                return i;
            }
        }
        throw new IllegalStateException("DataStore list and map are out of sync");
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Read-only iterator over a snapshot list (custom Iterator implementation).
     *
     * @param <E> element type
     */
    private static final class SnapshotIterator<E> implements Iterator<E> {
        private final List<E> snapshot;
        private int position;

        SnapshotIterator(List<E> snapshot) {
            this.snapshot = snapshot;
        }

        @Override
        public boolean hasNext() {
            return position < snapshot.size();
        }

        @Override
        public E next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            return snapshot.get(position++);
        }
    }
}
