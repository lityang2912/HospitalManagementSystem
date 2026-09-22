/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms;

import javax.swing.*;

/**
 *
 * @author hi6to
 */
public class ManagerGUI extends JFrame {
    
    private manager currentManager;

    public ManagerGUI(manager currentmanager) {
        
        this.currentManager = currentmanager;

        setTitle("Medical Manager Dashboard");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);

        JLabel titleLabel = new JLabel("Medical Manager Dashboard");
        titleLabel.setBounds(150, 30, 250, 30);

        JButton profileButton = new JButton("Edit Profile");
        profileButton.setBounds(150, 80, 200, 40);
        
        profileButton.addActionListener(e -> {
            EditProfileGUI editProfileGUI = new EditProfileGUI(currentManager);
            editProfileGUI.setVisible(true);
        });

        JButton departmentButton = new JButton("Manage Departments");
        departmentButton.setBounds(150, 130, 200, 40);
        
        departmentButton.addActionListener(e -> {
            DepartmentGUI departmentGUI = new DepartmentGUI();
            departmentGUI.setVisible(true);
        });

        JButton shiftButton = new JButton("Manage Doctor Shifts");
        shiftButton.setBounds(150, 180, 200, 40);

        shiftButton.addActionListener(e -> {
            DoctorShiftGUI doctorShiftGUI = new DoctorShiftGUI();
            doctorShiftGUI.setVisible(true);
        });
        
        JButton reportButton = new JButton("View Hospital Reports");
        reportButton.setBounds(150, 230, 200, 40);
        
        reportButton.addActionListener(e -> {
            HospitalReportGUI reportGUI =
                    new HospitalReportGUI();

            reportGUI.setVisible(true);
        });

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBounds(150, 280, 200, 40);
        
        logoutButton.addActionListener(e -> {
            dispose();
        });

        panel.add(titleLabel);
        panel.add(profileButton);
        panel.add(departmentButton);
        panel.add(shiftButton);
        panel.add(reportButton);
        panel.add(logoutButton);

        add(panel);
    }
}