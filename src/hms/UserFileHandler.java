package hms;

/**
 * Persists user accounts to users.txt.
 *
 * Line format: userId,username,password,name,role
 *   e.g. P001,patient1,sarah5528,Sarah,PATIENT
 *
 * fromLine() acts as a small factory: it looks at the role column and
 * builds the matching subclass (Patient, manager, ...), so the rest of the
 * system can rely on "instanceof Patient" or on the object's own behaviour
 * instead of comparing role strings everywhere. Roles whose subclass has
 * no constructor yet fall back to a plain user.
 *
 * @author Yousef
 */
public class UserFileHandler extends FileHandler<User> {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_DOCTOR = "DOCTOR";
    public static final String ROLE_MANAGER = "MANAGER";
    public static final String ROLE_PATIENT = "PATIENT";

    public UserFileHandler() {
        super("data/users.txt");
    }

    @Override
    protected String toLine(User obj) {
        return obj.getId() + "," + obj.getUsername() + "," + obj.getPassword() + "," + obj.getName() + "," + obj.getRole();
    }

    @Override
    protected User fromLine(String line) {
        String[] parts = line.split(",");
        if (parts.length < 5) {
            return null;                      // damaged line: skipped by loadAll()
        }
        String id = parts[0].trim();
        String username = parts[1].trim();
        String password = parts[2].trim();
        String name = parts[3].trim();
        String role = parts[4].trim();

        // Factory: build the subclass that matches the role, so the login
        // screen can dispatch with instanceof and each role gets its own
        // dashboard. Unknown roles fall back to a plain user.
        if (isRole(role, ROLE_PATIENT)) {
            return new Patient(id, username, password, name);
        }
        if (isRole(role, ROLE_MANAGER)) {
            return new Manager(id, username, password, name);
        }
        if (isRole(role, ROLE_DOCTOR)) {
            return new Doctor(id, username, password, name);
        }
        return new User(id, username, password, name, role);   // e.g. ADMIN
    }

    /**
     * Role matching that tolerates the different spellings used across the
     * modules ("MANAGER", "Medical Manager", "Medical Managers"), so a user
     * created on any screen still reaches the right dashboard.
     */
    public static boolean isRole(String role, String expected) {
        return role != null && role.trim().toUpperCase().contains(expected);
    }
}