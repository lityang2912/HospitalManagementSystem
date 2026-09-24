/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.manager;

import hms.Manager;

import javax.swing.*;

/**
 *
 * @author hi6to
 */
public class ManagerGUI extends JFrame {
    
    private Manager currentManager;

    public ManagerGUI(Manager currentmanager) {
        
        this.currentManager = currentmanager;

        setTitle("Medical Manager Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JButton profileButton = new JButton("Edit Profile");
        profileButton.addActionListener(e ->
                hms.Theme.navigate(this, new EditProfileGUI(currentManager)));

        JButton departmentButton = new JButton("Manage Departments");
        JButton shiftButton = new JButton("Manage Doctor Shifts");
        JButton reportButton = new JButton("View Hospital Reports");

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            dispose();
            new hms.LoginGUI().setVisible(true);
        });

        // Standard menu layout shared by every role's dashboard
        // Grid order: main tasks first, Edit Profile last, Logout on its own
        hms.Theme.menu(this, "Welcome, " + currentManager.getName(),
                departmentButton, shiftButton, reportButton, profileButton, logoutButton);
    }
}