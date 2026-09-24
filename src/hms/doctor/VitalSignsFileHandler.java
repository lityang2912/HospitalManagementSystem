/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author User
 */
package hms.doctor;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class VitalSignsFileHandler {

    private static final String FILE_PATH = "data/vitals.txt";

    // Generate the next Vital ID: V001, V002, V003...
    public static String generateNextVitalId() {

        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return "V001";
        }

        int highestNumber = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",", 7);

                if (parts.length != 7) {
                    continue;
                }

                String vitalId = parts[0].trim();

                if (vitalId.startsWith("V")) {

                    try {
                        int number = Integer.parseInt(vitalId.substring(1));

                        if (number > highestNumber) {
                            highestNumber = number;
                        }

                    } catch (NumberFormatException e) {
                        // Ignore invalid Vital ID
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading vitals.txt: " + e.getMessage());
        }

        return String.format("V%03d", highestNumber + 1);
    }

    // Save vital signs to vitals.txt
    public static boolean saveVitalSigns(VitalSigns vitalSigns) {

        if (vitalSigns == null) {
            return false;
        }

        try (FileWriter writer = new FileWriter(FILE_PATH, true);
             BufferedWriter bufferedWriter = new BufferedWriter(writer)) {

            bufferedWriter.write(vitalSigns.toFileLine());
            bufferedWriter.newLine();

            return true;

        } catch (IOException e) {

            System.out.println("Error saving vital signs: " + e.getMessage());
            return false;
        }
    }

    // Read all vital signs from vitals.txt
    public static List<VitalSigns> readVitalSigns() {

        List<VitalSigns> vitalSignsList = new ArrayList<>();

        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return vitalSignsList;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",", 7);

                if (parts.length != 7) {
                    continue;
                }

                String vitalId = parts[0].trim();
                String patientId = parts[1].trim();
                String doctorId = parts[2].trim();
                String bloodPressure = parts[3].trim();
                String heartRate = parts[4].trim();
                String temperature = parts[5].trim();
                String date = parts[6].trim();

                VitalSigns vitalSigns = new VitalSigns(
                        vitalId,
                        patientId,
                        doctorId,
                        bloodPressure,
                        heartRate,
                        temperature,
                        date
                );

                vitalSignsList.add(vitalSigns);
            }

        } catch (IOException e) {

            System.out.println("Error reading vitals.txt: " + e.getMessage());
        }

        return vitalSignsList;
    }
}
