package hms.admin;

import hms.User;
import hms.UserFileHandler;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author litya
 */
import java.util.List;

/**
 * Controller class that handles all user management business logic and file I/O operations for data/users.txt.
 */
public class UserController {

    private final UserFileHandler fileHandler = new UserFileHandler();

    /**
     * Loads all user records from data/users.txt via UserFileHandler.
     */
    public List<User> loadAllUsers() {
        return fileHandler.loadAll();
    }

    /**
     * Handles User Creation logic, validation, auto-username, and non-colliding ID generation.
     */
    public boolean createUser(Object selectedRoleItem, String name, String password) throws IllegalArgumentException {
        if (selectedRoleItem == null) {
            throw new IllegalArgumentException("Please select a role.");
        }
        String role = selectedRoleItem.toString().trim();
        name = (name == null) ? "" : name.trim();
        password = (password == null) ? "" : password.trim();

        if (name.isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("Name and Password fields cannot be empty.");
        }

        // Auto-generate username from full name (e.g. "John Doe" -> "johndoe")
        String username = name.toLowerCase().replaceAll("\\s+", "");

        List<User> existingUsers = loadAllUsers();
        for (User u : existingUsers) {
            if (u.getUsername() != null && u.getUsername().equalsIgnoreCase(username)) {
                throw new IllegalArgumentException("User already exists with generated username: " + username);
            }
        }

        String prefix = "U";
        if (role.equalsIgnoreCase("Admin")) prefix = "A";
        else if (role.equalsIgnoreCase("Doctor")) prefix = "D";
        else if (role.equalsIgnoreCase("Manager")) prefix = "M";
        else if (role.equalsIgnoreCase("Patient")) prefix = "P";

        // Find highest existing numerical suffix for this prefix to avoid duplicate IDs after deletions
        int maxIdNum = 0;
        for (User u : existingUsers) {
            if (u.getId() != null && u.getId().startsWith(prefix)) {
                try {
                    int idNum = Integer.parseInt(u.getId().substring(prefix.length()));
                    if (idNum > maxIdNum) {
                        maxIdNum = idNum;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore non-standard ID formats
                }
            }
        }

        String generatedId = prefix + String.format("%03d", maxIdNum + 1);
        User newUser = new User(generatedId, username, password, name, role);
        existingUsers.add(newUser);

        fileHandler.saveAll(existingUsers);
        return true;
    }

    /**
     * Looks up internal User ID based on username selected from the JTable.
     */
    public String findUserIdByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        List<User> users = loadAllUsers();
        for (User u : users) {
            if (u.getUsername() != null && u.getUsername().equalsIgnoreCase(username.trim())) {
                return u.getId();
            }
        }
        return null;
    }

    /**
     * Handles updating an existing user's details.
     */
    public boolean updateUser(String id, String username, String name, String password, String role) throws IllegalArgumentException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("No user selected from the table.");
        }
        if (username == null || username.trim().isEmpty() || 
            name == null || name.trim().isEmpty() || 
            password == null || password.trim().isEmpty() || 
            role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("All fields must be filled.");
        }

        List<User> users = loadAllUsers();
        boolean updated = false;

        for (User u : users) {
            if (u.getId() != null && u.getId().equalsIgnoreCase(id.trim())) {
                u.setUsername(username.trim());
                u.setName(name.trim());
                u.setPassword(password.trim());
                u.setRole(role.trim());
                updated = true;
                break;
            }
        }

        if (updated) {
            fileHandler.saveAll(users);
        }
        return updated;
    }

    /**
     * Deletes strictly the single selected user matching the unique ID.
     */
    public boolean deleteUser(String id) throws IllegalArgumentException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("No user selected from the table.");
        }

        List<User> users = loadAllUsers();
        User targetUser = null;

        // Find strictly the single user matching the target ID
        for (User u : users) {
            if (u.getId() != null && u.getId().equalsIgnoreCase(id.trim())) {
                targetUser = u;
                break; // Stop loop immediately once target object is found
            }
        }

        if (targetUser != null) {
            users.remove(targetUser); // Remove ONLY this specific record
            fileHandler.saveAll(users); // Persist remaining users back to file
            return true;
        } else {
            throw new IllegalArgumentException("Selected user could not be found.");
        }
    }
}