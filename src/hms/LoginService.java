package hms;

import java.util.ArrayList;
import java.util.List;

/**
 * Authenticates users against users.txt. The GUI asks this class "who is
 * this?" and gets back a user object (or null); it never reads the file
 * or compares passwords itself.
 *
 * @author Yousef
 */
public class LoginService {

    private final UserFileHandler fileHandler;
    private final List<user> users;

    public LoginService() {
        this(new UserFileHandler());
    }

    public LoginService(UserFileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.users = fileHandler.loadAll();
    }

    /**
     * Returns the matching user, or null if the username/password pair is
     * wrong. Username is case-insensitive, password is exact.
     */
    public user login(String username, String password) {
        for (user u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim())
                    && u.getPassword().equals(password)) {
                return u;
            }
        }
        return null;
    }

    /** All users with the given role (e.g. every doctor for the booking screen). */
    public List<user> getUsersByRole(String role) {
        List<user> result = new ArrayList<>();
        for (user u : users) {
            if (u.getRole().equalsIgnoreCase(role)) {
                result.add(u);
            }
        }
        return result;
    }

    /**
     * Self-registration for patients. Validates, generates the next P-number
     * ID, saves to users.txt and returns the new account so the caller can
     * log them straight in. Throws IllegalArgumentException with a readable
     * message on any problem.
     */
    public Patient registerPatient(String username, String password, String name) {
        username = username.trim();
        name = name.trim();
        if (username.isEmpty() || password.isEmpty() || name.isEmpty()) {
            throw new IllegalArgumentException("Username, password and name are all required.");
        }
        if (username.contains(",") || password.contains(",") || name.contains(",")) {
            throw new IllegalArgumentException("Commas are not allowed in username, password or name.");
        }
        if (password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        if (usernameExists(username)) {
            throw new IllegalArgumentException("Username \"" + username + "\" is already taken.");
        }
        Patient patient = new Patient(IdGenerator.next("P", users), username, password, name);
        users.add(patient);
        saveAll();
        return patient;
    }

    public boolean usernameExists(String username) {
        for (user u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                return true;
            }
        }
        return false;
    }


    /** Writes any in-memory changes (e.g. an edited profile) back to users.txt. */
    public void saveAll() {
        fileHandler.saveAll(users);
    }
}
