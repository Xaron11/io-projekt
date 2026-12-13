package pl.put.poznan.jsontools.logic;

import java.util.Locale;

/**
 * Transforms supported by the API. The declaration order is the order in which they are applied:
 * filters (keep, remove) before formatting (minify, pretty).
 */
public enum TransformType {
    /** Keeps only selected properties. */
    KEEP,
    /** Removes selected properties. */
    REMOVE,
    /** Compact output. */
    MINIFY,
    /** Indented output. */
    PRETTY;

    /**
     * @return lower-case name, as used in request parameters and error messages
     */
    public String getName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
