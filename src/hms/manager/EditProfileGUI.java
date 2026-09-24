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
public class EditProfileGUI extends JFrame {
    private Manager currentManager;

    public EditProfileGUI(Manager currentManager) {
        
        this.currentManager = currentManager;

        setTitle("Edit Profile");
        setSize(620, 460);          // same size for every child screen
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);

        JLabel titleLabel = new JLabel("Edit Profile");
        titleLabel.setBounds(150, 20, 100, 30);

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setBounds(50, 70, 100, 30);

        JTextField usernameField = new JTextField(currentManager.getUsername());
        usernameField.setBounds(150, 70, 180, 30);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(50, 120, 100, 30);

        JPasswordField passwordField = new JPasswordField(currentManager.getPassword());
        passwordField.setBounds(150, 120, 180, 30);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(50, 170, 100, 30);

        JTextField nameField = new JTextField(currentManager.getName());
        nameField.setBounds(150, 170, 180, 30);

        JButton saveButton = new JButton("Save");
        saveButton.setBounds(100, 230, 100, 40);
        
        saveButton.addActionListener(e -> {

            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String name = nameField.getText().trim();

            if (username.isEmpty()
                    || password.isEmpty()
                    || name.isEmpty()) {

            JOptionPane.showMessageDialog(
                        this,
                        "Please fill in all fields."
                );

                return;
            }

            currentManager.setUsername(username);
            currentManager.setPassword(password);
            currentManager.setName(name);

            JOptionPane.showMessageDialog(
                    this,
                "Profile updated successfully."
        );

            dispose();
        });

        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBounds(210, 230, 100, 40);

        panel.add(titleLabel);
        panel.add(usernameLabel);
        panel.add(usernameField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(saveButton);
        panel.add(cancelButton);

        add(panel);
        setMinimumSize(getPreferredSize());
    }
}
