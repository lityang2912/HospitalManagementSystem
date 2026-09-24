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

public class DoctorShiftFileHandler {

    private static final String FILE_PATH = "data/doctor_shifts.txt";

    public static String generateNextShiftId() {

        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return "SHIFT001";
        }

        int highestNumber = 0;

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",", 5);

                if (parts.length != 5) {
                    continue;
                }

                String shiftId = parts[0].trim();

                if (shiftId.startsWith("SHIFT")) {

                    try {

                        int number =
                                Integer.parseInt(shiftId.substring(5));

                        if (number > highestNumber) {
                            highestNumber = number;
                        }

                    } catch (NumberFormatException e) {
                        // Ignore invalid Shift ID
                    }
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "Error reading doctor_shifts.txt: "
                    + e.getMessage()
            );
        }

        return String.format("SHIFT%03d", highestNumber + 1);
    }

    public static boolean saveShift(DoctorShift shift) {

        try (BufferedWriter writer =
                     new BufferedWriter(
                             new FileWriter(FILE_PATH, true))) {

            writer.write(shift.toFileLine());
            writer.newLine();

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Error saving shift: "
                    + e.getMessage()
            );

            return false;
        }
    }
    
    public static boolean updateShift(DoctorShift updatedShift) {

        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return false;
        }

        List<DoctorShift> shifts = readShifts();

        boolean found = false;

        for (int i = 0; i < shifts.size(); i++) {

            DoctorShift shift = shifts.get(i);

            if (shift.getShiftId().equals(updatedShift.getShiftId())) {

                shifts.set(i, updatedShift);
                found = true;
                break;
            }
        }

    if (!found) {
        return false;
    }

    try (BufferedWriter writer =
                 new BufferedWriter(new FileWriter(FILE_PATH))) {

        for (DoctorShift shift : shifts) {

            writer.write(shift.toFileLine());
            writer.newLine();
        }

        return true;

    } catch (IOException e) {

        System.out.println(
                "Error updating shift: "
                + e.getMessage()
        );

        return false;
    }
}

    public static List<DoctorShift> readShifts() {

        List<DoctorShift> shifts = new ArrayList<>();

        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return shifts;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",", 5);

                if (parts.length != 5) {
                    continue;
                }

                DoctorShift shift = new DoctorShift(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim(),
                        parts[4].trim()
                );

                shifts.add(shift);
            }

        } catch (IOException e) {

            System.out.println(
                    "Error reading shifts: "
                    + e.getMessage()
            );
        }

        return shifts;
    }
}