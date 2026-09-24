/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.doctor;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class NoteFileHandler {

    private static final String FILE_PATH = "data/notes.txt";

    // Generate the next Note ID: N001, N002, N003...
    public static String generateNextNoteId() {

        File file = new File(FILE_PATH);

        // If the file does not exist, start from N001
        if (!file.exists()) {
            return "N001";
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

                String[] parts = line.split(",", 5);

                // A valid note should have 5 fields
                if (parts.length != 5) {
                    continue;
                }

                String noteId = parts[0].trim();

                // Check that ID starts with N
                if (noteId.startsWith("N")) {

                    try {
                        int number = Integer.parseInt(noteId.substring(1));

                        if (number > highestNumber) {
                            highestNumber = number;
                        }

                    } catch (NumberFormatException e) {
                        // Ignore invalid Note ID
                    }
                }
            }

        } catch (IOException e) {

            System.out.println("Error reading notes.txt: " + e.getMessage());
        }

        return String.format("N%03d", highestNumber + 1);
    }


    // Save a consultation note to notes.txt
    public static boolean saveNote(ConsultationNote note) {

        if (note == null) {
            return false;
        }

        try (FileWriter writer = new FileWriter(FILE_PATH, true);
             BufferedWriter bufferedWriter = new BufferedWriter(writer)) {

            bufferedWriter.write(note.toFileLine());
            bufferedWriter.newLine();

            return true;

        } catch (IOException e) {

            System.out.println("Error saving note: " + e.getMessage());
            return false;
        }
    }


    // Read all consultation notes from notes.txt
    public static List<ConsultationNote> readNotes() {

        List<ConsultationNote> notes = new ArrayList<>();

        File file = new File(FILE_PATH);

        // If file does not exist, return an empty list
        if (!file.exists()) {
            return notes;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                // Skip empty lines
                if (line.isEmpty()) {
                    continue;
                }

                // Split into exactly 5 parts
                String[] parts = line.split(",", 5);

                // Skip damaged/invalid lines
                if (parts.length != 5) {
                    continue;
                }

                String noteId = parts[0].trim();
                String patientId = parts[1].trim();
                String doctorId = parts[2].trim();
                String date = parts[3].trim();
                String noteText = parts[4].trim();

                ConsultationNote note = new ConsultationNote(
                        noteId,
                        patientId,
                        doctorId,
                        date,
                        noteText
                );

                notes.add(note);
            }

        } catch (IOException e) {

            System.out.println("Error reading notes.txt: " + e.getMessage());
        }

        return notes;
    }
}
                                                    