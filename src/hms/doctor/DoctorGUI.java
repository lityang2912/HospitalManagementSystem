/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.doctor;

import hms.Doctor;

import javax.swing.*;
import java.awt.*;

public class DoctorGUI extends JFrame {

    private Doctor currentDoctor;

    public DoctorGUI(Doctor currentDoctor) {
        this.currentDoctor = currentDoctor;

        setTitle("Doctor Dashboard");
        setSize(400, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(7, 1, 10, 10));

        JLabel welcomeLabel = new JLabel(
                "Welcome, Dr. " + currentDoctor.getName(),
                SwingConstants.CENTER
        );

        // Edit Profile
        JButton editProfileButton = new JButton("Edit Profile");
        editProfileButton.addActionListener(e -> {
            EditDoctorProfileGUI window =
                    new EditDoctorProfileGUI(currentDoctor);
            window.setVisible(true);
        });

        // Patient Vital Signs
        JButton vitalSignsButton =
                new JButton("Patient Vital Signs");
        
        vitalSignsButton.addActionListener(e -> {
        VitalSignsGUI window =
            new VitalSignsGUI(currentDoctor);
        window.setVisible(true);
        });

        // Consultation Notes
        JButton consultationButton =
                new JButton("Consultation Notes");

        consultationButton.addActionListener(e -> {
            ConsultationNotesGUI window =
                    new ConsultationNotesGUI(currentDoctor);
            window.setVisible(true);
        });

        // Medication Prescription
        JButton prescriptionButton =
                new JButton("Medication Prescription");

        prescriptionButton.addActionListener(e -> {
            PrescriptionGUI window =
                    new PrescriptionGUI(currentDoctor);
            window.setVisible(true);
        });

        // Lab / X-Ray Request
        JButton requestButton =
                new JButton("Lab / X-Ray Request");
        
        requestButton.addActionListener(e -> {
        LabRequestGUI window =
            new LabRequestGUI(currentDoctor);
        window.setVisible(true);
        });

        // Logout
        JButton logoutButton =
                new JButton("Logout");

        logoutButton.addActionListener(e -> {
            dispose();
            new hms.LoginGUI().setVisible(true);
        });

        panel.add(welcomeLabel);
        panel.add(editProfileButton);
        panel.add(vitalSignsButton);
        panel.add(consultationButton);
        panel.add(prescriptionButton);
        panel.add(requestButton);
        panel.add(logoutButton);

        add(panel);
        hms.Theme.apply(this);
    }

    public static void main(String[] args) {

        Doctor currentDoctor = new Doctor(
                "D001",
                "doctor1",
                "password",
                "Ong",
                "General Medicine"
        );

        DoctorGUI window = new DoctorGUI(currentDoctor);
        window.setVisible(true);
    }
} 
