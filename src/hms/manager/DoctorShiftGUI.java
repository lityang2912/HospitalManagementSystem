/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.manager;

import hms.Doctor;

/**
 *
 * @author hi6to
 */
import javax.swing.*;
import java.util.List;

public class DoctorShiftGUI extends JFrame {

    private JTextField idField;
    private JTextField doctorIdField;
    private JTextField dateField;
    private JTextField startTimeField;
    private JTextField endTimeField;
    private JTextArea shiftArea;

    public DoctorShiftGUI() {

        setTitle("Manage Doctor Shift Rosters");
        setSize(600, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);

        JLabel titleLabel =
                new JLabel("Manage Doctor Shift Rosters");
        titleLabel.setBounds(180, 20, 250, 30);

        JLabel idLabel =
                new JLabel("Shift ID:");
        idLabel.setBounds(40, 70, 120, 30);

        idField = new JTextField();
        idField.setBounds(160, 70, 150, 30);

        JLabel doctorIdLabel =
                new JLabel("Doctor ID:");
        doctorIdLabel.setBounds(40, 115, 120, 30);

        doctorIdField = new JTextField();
        doctorIdField.setBounds(160, 115, 200, 30);

        JLabel dateLabel =
                new JLabel("Date:");
        dateLabel.setBounds(40, 160, 120, 30);

        dateField = new JTextField();
        dateField.setBounds(160, 160, 200, 30);

        JLabel startTimeLabel =
                new JLabel("Start Time:");
        startTimeLabel.setBounds(40, 205, 120, 30);

        startTimeField = new JTextField();
        startTimeField.setBounds(160, 205, 200, 30);

        JLabel endTimeLabel =
                new JLabel("End Time:");
        endTimeLabel.setBounds(40, 250, 120, 30);

        endTimeField = new JTextField();
        endTimeField.setBounds(160, 250, 200, 30);

        JButton addButton =
                new JButton("Add");
        addButton.setBounds(80, 300, 100, 40);

        JButton updateButton =
                new JButton("Update");
        updateButton.setBounds(200, 300, 100, 40);
        
        updateButton.addActionListener(e -> {

        String shiftId =
                idField.getText().trim();

        String doctorId =
                doctorIdField.getText().trim();

        String date =
                dateField.getText().trim();

        String startTime =
                startTimeField.getText().trim();

        String endTime =
                endTimeField.getText().trim();

        if (shiftId.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a Shift ID."
            );

            return;
        }

        if (doctorId.isEmpty()
                || date.isEmpty()
                || startTime.isEmpty()
                || endTime.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields."
            );

            return;
        }
        
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {

            JOptionPane.showMessageDialog(
                this,
                "Date must be in YYYY-MM-DD format."
        );

        return;
    }

    if (!startTime.matches("\\d{2}:\\d{2}")
            || !endTime.matches("\\d{2}:\\d{2}")) {

        JOptionPane.showMessageDialog(
                this,
                "Time must be in HH:MM format."
        );

        return;
    }
    
    int startMinutes =
            Integer.parseInt(startTime.substring(0, 2)) * 60
            + Integer.parseInt(startTime.substring(3, 5));

    int endMinutes =
            Integer.parseInt(endTime.substring(0, 2)) * 60
            + Integer.parseInt(endTime.substring(3, 5));

    if (endMinutes <= startMinutes) {

        JOptionPane.showMessageDialog(
                this,
                "End time must be later than start time."
        );

        return;
    }

        DoctorShift updatedShift =
                new DoctorShift(
                        shiftId,
                        doctorId,
                        date,
                        startTime,
                        endTime
                );

        boolean success =
                DoctorShiftFileHandler
                        .updateShift(updatedShift);

        if (success) {

            JOptionPane.showMessageDialog(
                    this,
                    "Doctor shift updated successfully."
            );

            clearFields();
            loadShifts();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Shift not found."
            );
        }
    });

        JButton refreshButton =
                new JButton("Refresh");
        refreshButton.setBounds(320, 300, 100, 40);

        JButton closeButton =
                new JButton("Close");
        closeButton.setBounds(230, 460, 100, 40);

    shiftArea = new JTextArea();
    shiftArea.setEditable(false);

        JScrollPane scrollPane =
                new JScrollPane(shiftArea);
        scrollPane.setBounds(40, 360, 500, 80);

        // Add button
        addButton.addActionListener(e -> {

            String doctorId =
                    doctorIdField.getText().trim();

            String date =
                    dateField.getText().trim();

            String startTime =
                    startTimeField.getText().trim();

            String endTime =
                    endTimeField.getText().trim();

            if (doctorId.isEmpty()
                    || date.isEmpty()
                    || startTime.isEmpty()
                    || endTime.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please fill in all fields."
                );

                return;
            }
            
            if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {

                JOptionPane.showMessageDialog(
                this,
                "Date must be in YYYY-MM-DD format."
            );

            return;
        }

        if (!startTime.matches("\\d{2}:\\d{2}")
                || !endTime.matches("\\d{2}:\\d{2}")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Time must be in HH:MM format."
            );

            return;
        }
        
        int startMinutes =
                Integer.parseInt(startTime.substring(0, 2)) * 60
                + Integer.parseInt(startTime.substring(3, 5));

        int endMinutes =
                Integer.parseInt(endTime.substring(0, 2)) * 60
            + Integer.parseInt(endTime.substring(3, 5));

        if (endMinutes <= startMinutes) {

            JOptionPane.showMessageDialog(
                    this,
                    "End time must be later than start time."
            );

            return;
        }

            String shiftId =
                    DoctorShiftFileHandler
                            .generateNextShiftId();

            DoctorShift shift =
                    new DoctorShift(
                            shiftId,
                            doctorId,
                            date,
                            startTime,
                            endTime
                    );

            boolean success =
                    DoctorShiftFileHandler
                            .saveShift(shift);

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Doctor shift added successfully."
                );

                clearFields();
                loadShifts();
            }
        });

        // Refresh button
        refreshButton.addActionListener(e -> {
            loadShifts();
        });

        // Close button
        closeButton.addActionListener(e -> {
            dispose();
        });

        panel.add(titleLabel);

        panel.add(idLabel);
        panel.add(idField);

        panel.add(doctorIdLabel);
        panel.add(doctorIdField);

        panel.add(dateLabel);
        panel.add(dateField);

        panel.add(startTimeLabel);
        panel.add(startTimeField);

        panel.add(endTimeLabel);
        panel.add(endTimeField);

        panel.add(addButton);
        panel.add(updateButton);
        panel.add(refreshButton);

        panel.add(scrollPane);
        panel.add(closeButton);

        add(panel);

        loadShifts();
    }

    private void loadShifts() {

        List<DoctorShift> shifts =
                DoctorShiftFileHandler.readShifts();

        shiftArea.setText("");

        for (DoctorShift shift : shifts) {

            shiftArea.append(
                    shift.getShiftId()
                    + " | "
                    + shift.getDoctorId()
                    + " | "
                    + shift.getDate()
                    + " | "
                    + shift.getStartTime()
                    + " | "
                    + shift.getEndTime()
                    + "\n"
            );
        }
    }

    private void clearFields() {

        idField.setText("");
        doctorIdField.setText("");
        dateField.setText("");
        startTimeField.setText("");
        endTimeField.setText("");
    }
}