/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms;

import javax.swing.*;
import java.awt.*;

public class DoctorGUI extends JFrame {

    private doctor currentDoctor;

    public DoctorGUI(doctor currentDoctor) {
        this.currentDoctor = currentDoctor;

        setTitle("Doctor Dashboard");
        setSize(400, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(7, 1, 10, 10));

        JLabel welcomeLabel = new JLabel(
                "Welcome, Dr. " + currentDoctor.getName(),
                SwingConstants.CENTER
        );

        JButton editProfileButton = new JButton("Edit Profile");
        editProfileButton.addActionListener(e -> {
        EditDoctorProfileGUI window = new EditDoctorProfileGUI(currentDoctor);
        window.setVisible(true);
        });
        JButton vitalSignsButton = new JButton("Patient Vital Signs");
        JButton consultationButton = new JButton("Consultation Notes");
        consultationButton.addActionListener(e -> {
        ConsultationNotesGUI window =
            new ConsultationNotesGUI(currentDoctor);
        window.setVisible(true);
         });
        JButton prescriptionButton = new JButton("Medication Prescription");
        JButton requestButton = new JButton("Lab / X-Ray Request");
        JButton logoutButton = new JButton("Logout");

        logoutButton.addActionListener(e -> dispose());

        panel.add(welcomeLabel);
        panel.add(editProfileButton);
        panel.add(vitalSignsButton);
        panel.add(consultationButton);
        panel.add(prescriptionButton);
        panel.add(requestButton);
        panel.add(logoutButton);

        add(panel);
    }

    public static void main(String[] args) {

        doctor currentDoctor = new doctor(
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
