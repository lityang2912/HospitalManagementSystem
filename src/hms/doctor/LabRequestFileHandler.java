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

public class LabRequestFileHandler {

    private static final String FILE_PATH = "data/lab_requests.txt";

    // Generate the next Request ID: LR001, LR002, LR003...
    public static String generateNextRequestId() {

        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return "LR001";
        }

        int highestNumber = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",", 6);

                if (parts.length != 6) {
                    continue;
                }

                String requestId = parts[0].trim();

                if (requestId.startsWith("LR")) {

                    try {
                        int number = Integer.parseInt(requestId.substring(2));

                        if (number > highestNumber) {
                            highestNumber = number;
                        }

                    } catch (NumberFormatException e) {
                        // Ignore invalid Request ID
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading lab_requests.txt: "
                    + e.getMessage());
        }

        return String.format("LR%03d", highestNumber + 1);
    }

    // Save a lab/X-ray request
    public static boolean saveRequest(LabRequest request) {

        if (request == null) {
            return false;
        }

        try (FileWriter writer = new FileWriter(FILE_PATH, true);
             BufferedWriter bufferedWriter = new BufferedWriter(writer)) {

            bufferedWriter.write(request.toFileLine());
            bufferedWriter.newLine();

            return true;

        } catch (IOException e) {

            System.out.println("Error saving request: "
                    + e.getMessage());

            return false;
        }
    }

    // Read all lab/X-ray requests
    public static List<LabRequest> readRequests() {

        List<LabRequest> requests = new ArrayList<>();

        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return requests;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",", 6);

                if (parts.length != 6) {
                    continue;
                }

                String requestId = parts[0].trim();
                String patientId = parts[1].trim();
                String doctorId = parts[2].trim();
                String testType = parts[3].trim();
                String date = parts[4].trim();
                String status = parts[5].trim();

                LabRequest request = new LabRequest(
                        requestId,
                        patientId,
                        doctorId,
                        testType,
                        date,
                        status
                );

                requests.add(request);
            }

        } catch (IOException e) {

            System.out.println("Error reading lab_requests.txt: "
                    + e.getMessage());
        }

        return requests;
    } 
}
