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

    public UserFileHandler() {
        super("data/users.txt");
    }

    @Override
    protected String toLine(user obj) {
        return obj.getId() + "," + obj.getUsername() + "," + obj.getPassword() + "," + obj.getName() + "," + obj.getRole();
    }

    @Override
    protected user fromLine(String line) {
        String[] parts = line.split(",");
        if (parts.length >= 5) {
            return new user(parts[0].trim(), parts[1].trim(), parts[2].trim(), parts[3].trim(), parts[4].trim());
        }
        return null;
    }
}