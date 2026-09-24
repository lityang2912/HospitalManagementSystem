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
        });

        cancelButton.addActionListener(e -> dispose());

        panel.add(saveButton);
        panel.add(cancelButton);

        add(panel);
        setMinimumSize(getPreferredSize());
    }
}

