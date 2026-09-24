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
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JButton editProfileButton = new JButton("Edit Profile");
        editProfileButton.addActionListener(e ->
                hms.Theme.navigate(this, new EditDoctorProfileGUI(currentDoctor)));

        JButton vitalSignsButton = new JButton("Patient Vital Signs");
        vitalSignsButton.addActionListener(e ->
                hms.Theme.navigate(this, new VitalSignsGUI(currentDoctor)));

        JButton consultationButton = new JButton("Consultation Notes");
        consultationButton.addActionListener(e ->
                hms.Theme.navigate(this, new ConsultationNotesGUI(currentDoctor)));

        JButton prescriptionButton = new JButton("Medication Prescription");
        prescriptionButton.addActionListener(e ->
                hms.Theme.navigate(this, new PrescriptionGUI(currentDoctor)));

        JButton requestButton = new JButton("Lab / X-Ray Request");
        requestButton.addActionListener(e ->
                hms.Theme.navigate(this, new LabRequestGUI(currentDoctor)));

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            dispose();
            new hms.LoginGUI().setVisible(true);
        });

        // Standard menu layout shared by every role's dashboard
        // Grid order: day-to-day tasks first, Edit Profile last, Logout on its own
        hms.Theme.menu(this, "Welcome, " + currentDoctor.getName(),
                vitalSignsButton, consultationButton, prescriptionButton,
                requestButton, editProfileButton, logoutButton);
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
