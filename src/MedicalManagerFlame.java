package hms;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class MedicalManagerFlame extends JFrame {
    private JTextField deptNameField, deptDescField;
    private JTextField doctorNameField, shiftTimeField;
    private JTextArea displayArea;

    private static final String DEPT_FILE = "departments.txt";
    private static final String SHIFT_FILE = "shifts.txt";

    public MedicalManagerFlame() {
        setTitle("Medical Manager Dashboard - APU Medical Centre");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // setings of layout
        setLayout(new BorderLayout());

        // organize function on tab
        JTabbedPane tabbedPane = new JTabbedPane();

        // tab 1: add and update departments
        tabbedPane.add("Manage Departments", createDepartmentPanel());

        // tab 2: design shift lotation
        tabbedPane.add("Doctor Shifts", createShiftPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // create department panel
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

        // Event: save department
        saveDeptBtn.addActionListener(e -> {
            String name = deptNameField.getText().trim();
            String desc = deptDescField.getText().trim();
            if (name.isEmpty() || desc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            saveDepartmentToFile(name, desc);
            JOptionPane.showMessageDialog(this, "Department saved successfully!");
            deptNameField.setText("");
            deptDescField.setText("");
        });

        // Event: show department
        viewDeptBtn.addActionListener(e -> {
            String data = loadDepartmentsFromFile();
            JOptionPane.showMessageDialog(this, data.isEmpty() ? "No departments found." : data, "Department List", JOptionPane.INFORMATION_MESSAGE);
        });

        return panel;
    }

    // create shift management panel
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

        // イベント処理: シフトの割り当て
        assignShiftBtn.addActionListener(e -> {
            String doc = doctorNameField.getText().trim();
            String shift = shiftTimeField.getText().trim();
            if (doc.isEmpty() || shift.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            saveShiftToFile(doc, shift);
            JOptionPane.showMessageDialog(this, "Shift assigned successfully!");
            doctorNameField.setText("");
            shiftTimeField.setText("");
        });

        // Event: show shift
        viewShiftBtn.addActionListener(e -> {
            String data = loadShiftsFromFile();
            JOptionPane.showMessageDialog(this, data.isEmpty() ? "No shifts found." : data, "Shift Roster", JOptionPane.INFORMATION_MESSAGE);
        });

        return panel;
    }

    // Save to text file
    private void saveDepartmentToFile(String name, String desc) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DEPT_FILE, true))) {
            pw.println(name + "," + desc);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load to text file
    private String loadDepartmentsFromFile() {
        StringBuilder sb = new StringBuilder();
        File file = new File(DEPT_FILE);
        if (!file.exists()) return "";
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    sb.append("Department: ").append(parts[0]).append(" | Details: ").append(parts[1]).append("\n");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return sb.toString();
    }

    // Save to text file (shift)
    private void saveShiftToFile(String doc, String shift) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(SHIFT_FILE, true))) {
            pw.println(doc + ":" + shift);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load to text file (shift)
    private String loadShiftsFromFile() {
        StringBuilder sb = new StringBuilder();
        File file = new File(SHIFT_FILE);
        if (!file.exists()) return "";
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length >= 2) {
                    sb.append("Doctor: ").append(parts[0]).append(" | Shift: ").append(parts[1]).append("\n");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return sb.toString();
    }

    // test movement of main function
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MedicalManagerFlame().setVisible(true);
        });
    }
}