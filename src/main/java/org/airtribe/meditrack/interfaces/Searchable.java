package org.airtribe.meditrack.interfaces;

import java.util.Locale;

/**
 * Implemented by objects that can be matched against a free-text query.
 */
public interface Searchable {

    /**
     * Tests whether this object matches the query.
     *
     * @param query free-text query
     * @return {@code true} if it matches; {@code false} for a null or blank query
     */
    boolean matches(String query);

    /**
     * Case-insensitive "contains" check shared by implementations.
     *
     * @param value the text being searched; may be null
     * @param query the text to look for; leading/trailing whitespace is ignored
     * @return {@code true} if {@code value} contains {@code query} ignoring case;
     *         {@code false} if either argument is null or the query is blank
     */
    default boolean matchesIgnoreCase(String value, String query) {
        if (value == null || query == null) {
            return false;
        }
        String needle = query.trim();
        if (needle.isEmpty()) {
            return false;
        }
        return value.toLowerCase(Locale.ROOT).contains(needle.toLowerCase(Locale.ROOT));
    }
}