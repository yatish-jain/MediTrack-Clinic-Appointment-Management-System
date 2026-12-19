package org.airtribe.meditrack.util;

import java.util.HashMap;
import java.util.Map;

/**
 * Creates unique IDs in the form {@code PREFIX-number}, for example {@code PAT-1},
 * {@code DOC-1} and {@code APT-1}. Each prefix has its own counter.
 * <p>
 * Stage 2 (Member 2) version: a simple counter-backed implementation behind the
 * stable singleton API {@link #getInstance()} / {@link #generateId(String)}.
 * Member 3 converts the internals to a lazy, thread-safe singleton using
 * {@code AtomicInteger} without changing these public signatures.
 */
public final class IdGenerator {

    private static final IdGenerator INSTANCE = new IdGenerator();

    private final Map<String, Integer> counters = new HashMap<>();

    private IdGenerator() {
    }

    /**
     * Returns the single shared generator.
     *
     * @return the IdGenerator instance
     */
    public static IdGenerator getInstance() {
        return INSTANCE;
    }

    /**
     * Generates the next ID for a prefix.
     *
     * @param prefix the prefix, trimmed and upper-cased (e.g. "pat" becomes "PAT")
     * @return a new unique ID such as {@code PAT-3}
     * @throws IllegalArgumentException if the prefix is null or blank
     */
    public synchronized String generateId(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            throw new IllegalArgumentException("ID prefix is required");
        }
        String key = prefix.trim().toUpperCase();
        int next = counters.getOrDefault(key, 0) + 1;
        counters.put(key, next);
        return key + "-" + next;
    }
}
