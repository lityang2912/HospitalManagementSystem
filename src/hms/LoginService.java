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

    /** Writes any in-memory changes (e.g. an edited profile) back to users.txt. */
    public void saveAll() {
        fileHandler.saveAll(users);
    }
}
