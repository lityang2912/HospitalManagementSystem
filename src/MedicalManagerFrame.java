package hms;

import javax.swing.*;
import java.awt.*;

public class MedicalManagerFrame extends JFrame {
    private JTextField deptNameField, deptDescField;
    private JTextField doctorNameField, shiftTimeField;
    
    // call logic class
    private MedicalManager manager = new MedicalManager();

    public MedicalManagerFrame() {
        setTitle("Medical Manager Dashboard - APU Medical Centre");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.add("Manage Departments", createDepartmentPanel());
        tabbedPane.add("Doctor Shifts", createShiftPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createDepartmentPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Department Name (e.g., Cardiology):"));
        deptNameField = new JTextField();
        panel.add(deptNameField);

        panel.add(new JLabel("Description / Modules:"));
        deptDescField = new JTextField();
        panel.add(deptDescField);

        JButton saveDeptBtn = new JButton("Save / Update Department");
        panel.add(saveDeptBtn);

        JButton viewDeptBtn = new JButton("View Departments");
        panel.add(viewDeptBtn);

        saveDeptBtn.addActionListener(e -> {
            String name = deptNameField.getText().trim();
            String desc = deptDescField.getText().trim();
            if (name.isEmpty() || desc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            manager.saveDepartment(name, desc);
            JOptionPane.showMessageDialog(this, "Department saved successfully!");
            deptNameField.setText("");
            deptDescField.setText("");
        });

        viewDeptBtn.addActionListener(e -> {
            String data = manager.loadDepartments();
            JOptionPane.showMessageDialog(this, data.isEmpty() ? "No departments found." : data, "Department List", JOptionPane.INFORMATION_MESSAGE);
        });

        return panel;
    }

    private JPanel createShiftPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Doctor Name:"));
        doctorNameField = new JTextField();
        panel.add(doctorNameField);

        panel.add(new JLabel("Shift Time (e.g., Mon 9:00 - 17:00):"));
        shiftTimeField = new JTextField();
        panel.add(shiftTimeField);

        JButton assignShiftBtn = new JButton("Assign Shift");
        panel.add(assignShiftBtn);

        JButton viewShiftBtn = new JButton("View Shifts");
        panel.add(viewShiftBtn);

        assignShiftBtn.addActionListener(e -> {
            String doc = doctorNameField.getText().trim();
            String shift = shiftTimeField.getText().trim();
            if (doc.isEmpty() || shift.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            manager.saveShift(doc, shift);
            JOptionPane.showMessageDialog(this, "Shift assigned successfully!");
            doctorNameField.setText("");
            shiftTimeField.setText("");
        });

        viewShiftBtn.addActionListener(e -> {
            String data = manager.loadShifts();
            JOptionPane.showMessageDialog(this, data.isEmpty() ? "No shifts found." : data, "Shift Roster", JOptionPane.INFORMATION_MESSAGE);
        });

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MedicalManagerFrame().setVisible(true);
        });
    }
}