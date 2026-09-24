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

public class VitalSignsGUI extends JFrame {

    private Doctor currentDoctor;

    private JTextField patientIdField;
    private JTextField bloodPressureField;
    private JTextField heartRateField;
    private JTextField temperatureField;
    private JTextField dateField;

    public VitalSignsGUI(Doctor currentDoctor) {

        this.currentDoctor = currentDoctor;

        setTitle("Patient Vital Signs");
        setSize(620, 460);          // same size for every child screen
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));

        // Patient ID
        panel.add(new JLabel("Patient ID:"));
        patientIdField = new JTextField();
        panel.add(patientIdField);

        // Blood Pressure
        panel.add(new JLabel("Blood Pressure:"));
        bloodPressureField = new JTextField();
        panel.add(bloodPressureField);

        // Heart Rate
        panel.add(new JLabel("Heart Rate:"));
        heartRateField = new JTextField();
        panel.add(heartRateField);

        // Temperature
        panel.add(new JLabel("Temperature:"));
        temperatureField = new JTextField();
        panel.add(temperatureField);

        // Date
        panel.add(new JLabel("Date:"));

        String today = new SimpleDateFormat("yyyy-MM-dd")
                .format(new Date());

        dateField = new JTextField(today);
        dateField.setEditable(false);
        panel.add(dateField);

        // Buttons
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> saveVitalSigns());

        cancelButton.addActionListener(e -> dispose());

        panel.add(saveButton);
        panel.add(cancelButton);

        add(panel);
        setMinimumSize(getPreferredSize());
    }

    private void saveVitalSigns() {

        String patientId = patientIdField.getText().trim();
        String bloodPressure = bloodPressureField.getText().trim();
        String heartRate = heartRateField.getText().trim();
        String temperature = temperatureField.getText().trim();
        String date = dateField.getText().trim();

        if (patientId.isEmpty()
                || bloodPressure.isEmpty()
                || heartRate.isEmpty()
                || temperature.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String vitalId =
                VitalSignsFileHandler.generateNextVitalId();

        VitalSigns vitalSigns = new VitalSigns(
                vitalId,
                patientId,
                currentDoctor.getId(),
                bloodPressure,
                heartRate,
                temperature,
                date
        );

        boolean saved =
                VitalSignsFileHandler.saveVitalSigns(vitalSigns);

        if (saved) {

            JOptionPane.showMessageDialog(
                    this,
                    "Vital signs saved successfully."
            );

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to save vital signs.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
