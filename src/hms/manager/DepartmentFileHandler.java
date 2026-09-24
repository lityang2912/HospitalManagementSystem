/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.manager;

/**
 *
 * @author hi6to
 */
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentFileHandler {

    private static final String FILE_PATH = "data/departments.txt";

    // Generate the next Department ID: DEP001, DEP002, DEP003...
    public static String generateNextDepartmentId() {

        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return "DEP001";
        }

        int highestNumber = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",", 3);

                if (parts.length != 3) {
                    continue;
                }

                String departmentId = parts[0].trim();

                if (departmentId.startsWith("DEP")) {

                    try {
                        int number = Integer.parseInt(departmentId.substring(3));

                        if (number > highestNumber) {
                            highestNumber = number;
                        }

                    } catch (NumberFormatException e) {
                        // Ignore invalid Department ID
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading departments.txt: " + e.getMessage());
        }

        return String.format("DEP%03d", highestNumber + 1);
    }

    // Save a new department
    public static boolean saveDepartment(Department department) {

        if (department == null) {
            return false;
        }

        try (FileWriter writer = new FileWriter(FILE_PATH, true);
             BufferedWriter bufferedWriter = new BufferedWriter(writer)) {

            bufferedWriter.write(department.toFileLine());
            bufferedWriter.newLine();

            return true;

        } catch (IOException e) {
            System.out.println("Error saving department: " + e.getMessage());
            return false;
        }
    }

    // Read all departments
    public static List<Department> readDepartments() {

        List<Department> departments = new ArrayList<>();

        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return departments;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",", 3);

                if (parts.length != 3) {
                    continue;
                }

                String departmentId = parts[0].trim();
                String departmentName = parts[1].trim();
                String description = parts[2].trim();

                Department department = new Department(
                        departmentId,
                        departmentName,
                        description
                );

                departments.add(department);
            }

        } catch (IOException e) {
            System.out.println("Error reading departments.txt: " + e.getMessage());
        }

        return departments;
    }

    // Update an existing department
    public static boolean updateDepartment(Department updatedDepartment) {

        List<Department> departments = readDepartments();

        boolean found = false;

        for (int i = 0; i < departments.size(); i++) {

            if (departments.get(i).getDepartmentId()
                    .equals(updatedDepartment.getDepartmentId())) {

                departments.set(i, updatedDepartment);
                found = true;
                break;
            }
        }

        if (!found) {
            return false;
        }

        try (FileWriter writer = new FileWriter(FILE_PATH, false);
             BufferedWriter bufferedWriter = new BufferedWriter(writer)) {

            for (Department department : departments) {
                bufferedWriter.write(department.toFileLine());
                bufferedWriter.newLine();
            }

            return true;

        } catch (IOException e) {
            System.out.println("Error updating department: " + e.getMessage());
            return false;
        }
    }
}