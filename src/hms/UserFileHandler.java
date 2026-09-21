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
public class UserFileHandler extends FileHandler<user> {

    public static final String FILE_PATH = "data/users.txt";

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_DOCTOR = "DOCTOR";
    public static final String ROLE_MANAGER = "MANAGER";
    public static final String ROLE_PATIENT = "PATIENT";

    public UserFileHandler() {
        super(FILE_PATH);
    }

    @Override
    protected String toLine(user u) {
        return String.join(SEPARATOR,
                u.getUserId(),
                u.getUsername(),
                u.getPassword(),
                u.getName(),
                u.getRole());
    }

    @Override
    protected user fromLine(String line) {
        String[] f = line.split(SEPARATOR);
        String userId = f[0].trim();
        String username = f[1].trim();
        String password = f[2].trim();
        String name = f[3].trim();
        String role = f[4].trim().toUpperCase();

        switch (role) {
            case ROLE_PATIENT:
                return new Patient(userId, username, password, name);
            case ROLE_MANAGER:
                return new manager(userId, username, password, name);
            case ROLE_DOCTOR:
                return new doctor(userId, username, password, name);
            default:
                // admin has no constructor yet (Member 1)
                return new user(userId, username, password, name, role);
        }
    }
}
