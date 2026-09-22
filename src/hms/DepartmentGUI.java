/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms;

/**
 *
 * @author hi6to
 */
import javax.swing.*;
import java.util.List;

public class DepartmentGUI extends JFrame {

    private JTextField idField;
    private JTextField nameField;
    private JTextField descriptionField;
    private JTextArea departmentArea;

    public DepartmentGUI() {

        setTitle("Manage Clinical Departments");
        setSize(550, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);

        JLabel titleLabel = new JLabel("Manage Clinical Departments");
        titleLabel.setBounds(170, 20, 250, 30);

        JLabel idLabel = new JLabel("Department ID:");
        idLabel.setBounds(40, 70, 120, 30);

        idField = new JTextField();
        idField.setBounds(160, 70, 150, 30);
        idField.setEditable(false);

        JLabel nameLabel = new JLabel("Department Name:");
        nameLabel.setBounds(40, 120, 120, 30);

        nameField = new JTextField();
        nameField.setBounds(160, 120, 250, 30);

        JLabel descriptionLabel = new JLabel("Description:");
        descriptionLabel.setBounds(40, 170, 120, 30);

        descriptionField = new JTextField();
        descriptionField.setBounds(160, 170, 250, 30);

        JButton addButton = new JButton("Add");
        addButton.setBounds(80, 220, 100, 40);

        JButton updateButton = new JButton("Update");
        updateButton.setBounds(200, 220, 100, 40);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBounds(320, 220, 100, 40);

        JButton closeButton = new JButton("Close");
        closeButton.setBounds(200, 420, 100, 40);

        departmentArea = new JTextArea();
        departmentArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(departmentArea);
        scrollPane.setBounds(40, 280, 450, 120);

        // Add button
        addButton.addActionListener(e -> {

            String departmentName = nameField.getText();
            String description = descriptionField.getText();

            if (departmentName.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a department name.");
                return;
            }

            String departmentId =
                    DepartmentFileHandler.generateNextDepartmentId();

            Department department = new Department(
                    departmentId,
                    departmentName,
                    description
            );

            boolean success =
                    DepartmentFileHandler.saveDepartment(department);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Department added successfully.");

                clearFields();
                loadDepartments();
            }
        });

        // Update button
        updateButton.addActionListener(e -> {

            String departmentId = idField.getText();
            String departmentName = nameField.getText();
            String description = descriptionField.getText();

            if (departmentId.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Enter a Department ID first.");
                return;
            }

            Department updatedDepartment = new Department(
                    departmentId,
                    departmentName,
                    description
            );

            boolean success =
                    DepartmentFileHandler.updateDepartment(updatedDepartment);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Department updated successfully.");

                clearFields();
                loadDepartments();

            } else {
                JOptionPane.showMessageDialog(this,
                        "Department not found.");
            }
        });

        // Refresh button
        refreshButton.addActionListener(e -> {
            loadDepartments();
        });

        // Close button
        closeButton.addActionListener(e -> {
            dispose();
        });

        panel.add(titleLabel);
        panel.add(idLabel);
        panel.add(idField);
        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(descriptionLabel);
        panel.add(descriptionField);
        panel.add(addButton);
        panel.add(updateButton);
        panel.add(refreshButton);
        panel.add(scrollPane);
        panel.add(closeButton);

        add(panel);

        loadDepartments();
    }

    private void loadDepartments() {

        List<Department> departments =
                DepartmentFileHandler.readDepartments();

        departmentArea.setText("");

        for (Department department : departments) {

            departmentArea.append(
                    department.getDepartmentId()
                    + " | "
                    + department.getDepartmentName()
                    + " | "
                    + department.getDescription()
                    + "\n"
            );
        }
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        descriptionField.setText("");
    }
}