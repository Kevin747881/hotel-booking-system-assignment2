package com.cjlu.hotel.util;

import java.util.List;

/**
 * Generates the next sequential, human-readable id (e.g. G-001, R-002)
 * by looking at the ids already in use.
 */
public final class IdGenerator {

    private IdGenerator() {
    }

    public static String next(String prefix, List<String> existingIds, int width) {
        int max = 0;
        for (String id : existingIds) {
            if (!id.startsWith(prefix)) {
                continue;
            }
            try {
                max = Math.max(max, Integer.parseInt(id.substring(prefix.length())));
            } catch (NumberFormatException ignored) {
                // skip ids that do not follow the expected numeric suffix
            }
        }
        return prefix + String.format("%0" + width + "d", max + 1);
    }
}
