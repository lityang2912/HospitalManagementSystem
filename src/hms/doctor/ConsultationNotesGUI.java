/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author User
 */
package hms.doctor;

import hms.Doctor;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ConsultationNotesGUI extends JFrame {

    private Doctor currentDoctor;

    private JTextField patientIdField;
    private JTextField dateField;
    private JTextArea notesArea;

    public ConsultationNotesGUI(Doctor currentDoctor) {

        this.currentDoctor = currentDoctor;

        setTitle("Consultation Notes");
        setSize(620, 460);          // same size for every child screen
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

        // Patient ID
        panel.add(new JLabel("Patient ID:"));
        patientIdField = new JTextField();
        panel.add(patientIdField);

        // Doctor ID
        panel.add(new JLabel("Doctor ID:"));
        JTextField doctorIdField =
        new JTextField(currentDoctor.getId());
        doctorIdField.setEditable(false);
        panel.add(doctorIdField);

        // Date
        panel.add(new JLabel("Date:"));

        String today = new SimpleDateFormat("dd/MM/yyyy")
                .format(new Date());

        dateField = new JTextField(today);
        dateField.setEditable(false);
        panel.add(dateField);

        // Notes
        panel.add(new JLabel("Consultation Notes:"));

        notesArea = new JTextArea();
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(notesArea);
        panel.add(scrollPane);

        // Buttons
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> {
            // Saving will be added later
            
    String patientId = patientIdField.getText().trim();
    String date = dateField.getText().trim();
    String notes = notesArea.getText().trim();

    if (patientId.isEmpty() || date.isEmpty() || notes.isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "Please fill in all fields.");
        return;
    }

    String noteId = NoteFileHandler.generateNextNoteId();

    ConsultationNote note = new ConsultationNote(
            noteId,
            patientId,
            currentDoctor.getId(),
            date,
            notes
    );

    if (NoteFileHandler.saveNote(note)) {
        JOptionPane.showMessageDialog(this,
                "Consultation note saved successfully.");
        dispose();
    } else {
        JOptionPane.showMessageDialog(this,
                "Failed to save consultation note.");
    }
});
 
panel.add(saveButton);
panel.add(cancelButton);

cancelButton.addActionListener(event -> dispose());

add(panel);
}
}

