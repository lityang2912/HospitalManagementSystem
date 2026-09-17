package hms.patient;

import hms.LoginService;
import hms.UserFileHandler;
import hms.user;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Read-only lookup of doctors (userId -> name) for the booking screen.
 * Reads through the shared UserFileHandler, so the patient module never
 * parses users.txt itself.
 *
 * @author Yousef
 */
public class DoctorDirectory {

    /** Returns doctors in file order, keyed by userId (empty if none registered). */
    public static Map<String, String> loadDoctors() {
        Map<String, String> doctors = new LinkedHashMap<>();
        for (user u : new LoginService().getUsersByRole(UserFileHandler.ROLE_DOCTOR)) {
            doctors.put(u.getUserId(), u.getName());
        }
        return doctors;
    }
}
