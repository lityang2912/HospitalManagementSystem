package hms.doctor;

import hms.Doctor;

import javax.swing.*;
import java.awt.*;

public class EditDoctorProfileGUI extends JFrame {

    private Doctor currentDoctor;

    private JTextField nameField;
    private JTextField usernameField;
    private JTextField specializationField;

    public EditDoctorProfileGUI(Doctor currentDoctor) {
        this.currentDoctor = currentDoctor;

        setTitle("Edit Doctor Profile");
        setSize(620, 460);          // same size for every child screen
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));

        panel.add(new JLabel("Name:"));
        nameField = new JTextField(currentDoctor.getName());
        panel.add(nameField);

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField(currentDoctor.getUsername());
        panel.add(usernameField);

        panel.add(new JLabel("Specialization:"));
        specializationField =
                new JTextField(currentDoctor.getSpecialization());
        panel.add(specializationField);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> saveProfile());
        cancelButton.addActionListener(e -> dispose());

        panel.add(saveButton);
        panel.add(cancelButton);

        add(panel);
        setMinimumSize(getPreferredSize());
    }

    private void saveProfile() {

        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String specialization = specializationField.getText().trim();

        if (name.isEmpty() || username.isEmpty() || specialization.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        currentDoctor.setName(name);
        currentDoctor.setUsername(username);
        currentDoctor.setSpecialization(specialization);

        JOptionPane.showMessageDialog(
                this,
                "Profile updated successfully."
        );

        dispose();
    }
}
