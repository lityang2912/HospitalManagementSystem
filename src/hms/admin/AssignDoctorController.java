/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.admin;

import hms.User;

import java.util.List;
/**
 *
 * @author litya
 */
public class AssignDoctorController {

    private final AssignmentFileHandler fileHandler = new AssignmentFileHandler();
    private final UserController userController = new UserController();

    /**
     * Filters registered accounts by role from users.txt.
     */
    public List<User> getUsersByRole(String roleName) {
        List<User> allUsers = userController.loadAllUsers();
        List<User> filtered = new java.util.ArrayList<>();
        for (User u : allUsers) {
            if (u.getRole().equalsIgnoreCase(roleName)) {
                filtered.add(u);
            }
        }
        return filtered;
    }

    /**
     * Loads all current assignments using FileHandler.loadAll().
     */
    public List<DoctorAssignment> loadAssignments() {
        return fileHandler.loadAll();
    }

    /**
     * Saves or updates a doctor-manager assignment record using FileHandler.saveAll().
     */
    public boolean saveAssignment(Object doctorItem, Object managerItem) throws IllegalArgumentException {
        if (doctorItem == null || managerItem == null) {
            throw new IllegalArgumentException("Please select both a Doctor and a Manager.");
        }

        String doctorStr = doctorItem.toString();
        String managerStr = managerItem.toString();

        String docId = extractId(doctorStr);
        String docName = extractName(doctorStr);
        String mgrId = extractId(managerStr);
        String mgrName = extractName(managerStr);

        List<DoctorAssignment> list = loadAssignments();

        // Remove previous assignment if the doctor was assigned to someone else
        list.removeIf(a -> a.getDoctorId().equalsIgnoreCase(docId));
        list.add(new DoctorAssignment(docId, docName, mgrId, mgrName));

        // Persist through inherited FileHandler logic
        fileHandler.saveAll(list);
        return true;
    }

    private String extractId(String comboText) {
        if (comboText.contains("(") && comboText.contains(")")) {
            return comboText.substring(comboText.indexOf("(") + 1, comboText.indexOf(")")).trim();
        }
        return comboText.trim();
    }

    private String extractName(String comboText) {
        if (comboText.contains("(")) {
            return comboText.substring(0, comboText.indexOf("(")).trim();
        }
        return comboText.trim();
    }
}