
package com.airtribe.meditrack.util;

import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerator {

    // Lazy Singleton
    private static IdGenerator instance;

    private final AtomicInteger counter = new AtomicInteger(1000);

    private IdGenerator() {
    }

    public static synchronized IdGenerator getInstance() {

        if (instance == null) {
            instance = new IdGenerator();
        }

        return instance;
    }

    public int generateId() {
        return counter.incrementAndGet();
    }
}
