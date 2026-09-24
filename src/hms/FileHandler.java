package hms;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Generic base class for every text-file handler in the system.
 *
 * The read loop and write loop are identical for appointments, bills and
 * feedback; the only thing that differs is how ONE object becomes ONE line
 * and back. So the loops live here, written once, and each subclass fills
 * in only the two abstract conversion methods.
 *
 * <T> is the model type the subclass handles (e.g. Appointment), so callers
 * get a List<Appointment> back with no casting.
 *
 * @author Yousef
 */
public abstract class FileHandler<T> {

    /** Field separator inside one line of the text file. */
    protected static final String SEPARATOR = ",";

    private final String filePath;

    protected FileHandler(String filePath) {
        this.filePath = filePath;
    }

    // ---------- What each subclass must provide ----------

    /** Converts one object into one line of text (fields joined by SEPARATOR). */
    protected abstract String toLine(T obj);

    /** Rebuilds one object from one line of text. */
    protected abstract T fromLine(String line);

    // ---------- Shared behaviour (written once, used by every subclass) ----------

    /**
     * Reads every line of the file into a list of objects.
     * A missing file is a valid state (first run), not an error, so it
     * returns an empty list rather than crashing.
     */
    public List<T> loadAll() {
        List<T> items = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return items;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                // Dynamic dispatch: the parent's loop calls whichever
                // fromLine() the concrete subclass implemented.
                T item = fromLine(line);
                if (item != null) {          // a damaged line is skipped, not fatal
                    items.add(item);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read " + filePath + ": " + e.getMessage());
        }
        return items;
    }

    /**
     * Rewrites the whole file from the given list. A text file cannot edit
     * one line in place, so every save replaces the file completely.
     * Creates the file (and its folder) if they do not exist yet.
     */
    public void saveAll(List<T> items) {
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (T item : items) {
                writer.write(toLine(item));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Could not write " + filePath + ": " + e.getMessage());
        }
    }
}
