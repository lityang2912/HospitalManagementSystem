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
        validateProfile(username, password, name, null);
        Patient patient = new Patient(IdGenerator.next("P", users), username, password, name);
        users.add(patient);
        saveAll();
        return patient;
    }

    /**
     * Applies edits to an existing account and saves users.txt. Same rules
     * as registration, except the user's own current username is not
     * counted as "taken".
     */
    public void updateProfile(user account, String username, String password, String name) {
        username = username.trim();
        name = name.trim();
        validateProfile(username, password, name, account);
        account.setUsername(username);
        account.setPassword(password);
        account.setName(name);
        saveAll();
    }

    // ---------- Validation rules (one place, used by every screen) ----------

    public static final int MIN_PASSWORD_LENGTH = 6;

    /**
     * Throws IllegalArgumentException with a readable message if any field
     * breaks the rules. {@code self} is the account being edited (so its own
     * username is allowed), or null when registering.
     */
    private void validateProfile(String username, String password, String name, user self) {
        if (username.isEmpty() || password.isEmpty() || name.isEmpty()) {
            throw new IllegalArgumentException("Username, password and name are all required.");
        }
        if (username.contains(",") || password.contains(",") || name.contains(",")) {
            throw new IllegalArgumentException("Commas are not allowed in username, password or name.");
        }
        if (username.contains(" ")) {
            throw new IllegalArgumentException("Username cannot contain spaces.");
        }
        validatePassword(password);
        boolean sameAsOwn = self != null && self.getUsername().equalsIgnoreCase(username);
        if (!sameAsOwn && usernameExists(username)) {
            throw new IllegalArgumentException("Username \"" + username + "\" is already taken.");
        }
    }

    /**
     * Password policy: at least MIN_PASSWORD_LENGTH characters, containing
     * at least one letter and one digit, no spaces.
     */
    public static void validatePassword(String password) {
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        if (password.contains(" ")) {
            throw new IllegalArgumentException("Password cannot contain spaces.");
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        if (!hasLetter || !hasDigit) {
            throw new IllegalArgumentException("Password must contain both letters and numbers.");
        }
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
