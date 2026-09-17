package hms.patient;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Read-only lookup of doctors (userId -> name) for the booking screen.
 *
 * TEMPORARY: reads users.txt directly because Member 1's user file
 * handler does not exist yet. Once it does, replace loadDoctors() with a
 * call to that handler filtered by role, and delete the file parsing here.
 *
 * users.txt format: userId,username,password,name,role
 *
 * @author Yousef
 */
public class DoctorDirectory {

    private static final String DOCTOR_ROLE = "DOCTOR";

    /** Locations tried in order, so it works before and after users.txt moves to data/. */
    private static final String[] CANDIDATE_PATHS = {
        "data/users.txt",
        "src/hms/users.txt"
    };

    /** Returns doctors in file order, keyed by userId, or an empty map if the file is missing. */
    public static Map<String, String> loadDoctors() {
        Map<String, String> doctors = new LinkedHashMap<>();
        File file = findUsersFile();
        if (file == null) {
            return doctors;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] f = line.split(",");
                if (f.length >= 5 && f[4].trim().equalsIgnoreCase(DOCTOR_ROLE)) {
                    doctors.put(f[0].trim(), f[3].trim());
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read " + file + ": " + e.getMessage());
        }
        return doctors;
    }

    private static File findUsersFile() {
        for (String path : CANDIDATE_PATHS) {
            File f = new File(path);
            if (f.exists()) {
                return f;
            }
        }
        return null;
    }
}
