package hms;

import java.util.List;

/**
 * Generates the next ID in the PREFIX + 3-digit style (A001, A002, ...).
 *
 * Works for any list of Identifiable objects: it scans the numeric part of
 * every existing ID with the given prefix and returns max + 1. Because
 * records are never deleted (only marked cancelled), IDs are never reused.
 *
 * @author Yousef
 */
public final class IdGenerator {

    private IdGenerator() {
        // utility class, not meant to be instantiated
    }

    public static String next(String prefix, List<? extends Identifiable> existing) {
        int max = 0;
        for (Identifiable item : existing) {
            String id = item.getId();
            if (id.startsWith(prefix)) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(prefix.length())));
                } catch (NumberFormatException ignored) {
                    // an ID that doesn't follow the pattern is skipped
                }
            }
        }
        return String.format("%s%03d", prefix, max + 1);
    }
}
