/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.doctor;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PrescriptionFileHandler {

    private static final String FILE_PATH = "data/prescriptions.txt";

    // Generate the next Prescription ID: RX001, RX002, RX003...
    public static String generateNextPrescriptionId() {

        File file = new File(FILE_PATH);

        // If the file does not exist, start from RX001
        if (!file.exists()) {
            return "RX001";
        }

        int highestNumber = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                // Skip empty lines
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",", 6);

                // A valid prescription should have 6 fields
                if (parts.length != 6) {
                    continue;
                }

                String prescriptionId = parts[0].trim();

                // Check that ID starts with RX
                if (prescriptionId.startsWith("RX")) {

                    try {
                        int number = Integer.parseInt(prescriptionId.substring(2));

                        if (number > highestNumber) {
                            highestNumber = number;
                        }

                    } catch (NumberFormatException e) {
                        // Ignore invalid Prescription ID
                    }
                }
            }

        } catch (IOException e) {

            System.out.println("Error reading prescriptions.txt: " + e.getMessage());
        }

        return String.format("RX%03d", highestNumber + 1);
    }


    // Save a prescription to prescriptions.txt
    public static boolean savePrescription(Prescription prescription) {

        if (prescription == null) {
            return false;
        }

        try (FileWriter writer = new FileWriter(FILE_PATH, true);
             BufferedWriter bufferedWriter = new BufferedWriter(writer)) {

            bufferedWriter.write(prescription.toFileLine());
            bufferedWriter.newLine();

            return true;

        } catch (IOException e) {

            System.out.println("Error saving prescription: " + e.getMessage());
            return false;
        }
    }


    // Read all prescriptions from prescriptions.txt
    public static List<Prescription> readPrescriptions() {

        List<Prescription> prescriptions = new ArrayList<>();

        File file = new File(FILE_PATH);

        // If file does not exist, return an empty list
        if (!file.exists()) {
            return prescriptions;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                // Skip empty lines
                if (line.isEmpty()) {
                    continue;
                }

                // Split into exactly 6 parts
                String[] parts = line.split(",", 6);

                // Skip damaged/invalid lines
                if (parts.length != 6) {
                    continue;
                }

                String prescriptionId = parts[0].trim();
                String patientId = parts[1].trim();
                String doctorId = parts[2].trim();
                String medicine = parts[3].trim();
                String dosage = parts[4].trim();
                String date = parts[5].trim();

                Prescription prescription = new Prescription(
                        prescriptionId,
                        patientId,
                        doctorId,
                        medicine,
                        dosage,
                        date
                );

                prescriptions.add(prescription);
            }

        } catch (IOException e) {

            System.out.println("Error reading prescriptions.txt: " + e.getMessage());
        }

        return prescriptions;
    }
}

