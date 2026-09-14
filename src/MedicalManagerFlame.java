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

        // レイアウトの設定
        setLayout(new BorderLayout());

        // タブで機能をまとめる
        JTabbedPane tabbedPane = new JTabbedPane();

        // タブ1: 専門診療科の作成・更新
        tabbedPane.add("Manage Departments", createDepartmentPanel());

        // タブ2: シフトローテーションの設計
        tabbedPane.add("Doctor Shifts", createShiftPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // 専門診療科パネルの作成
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

        // イベント処理: 診療科の保存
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

        // イベント処理: 診療科の表示
        viewDeptBtn.addActionListener(e -> {
            String data = loadDepartmentsFromFile();
            JOptionPane.showMessageDialog(this, data.isEmpty() ? "No departments found." : data, "Department List", JOptionPane.INFORMATION_MESSAGE);
        });

        return panel;
    }

    // シフト管理パネルの作成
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

        // イベント処理: シフトの表示
        viewShiftBtn.addActionListener(e -> {
            String data = loadShiftsFromFile();
            JOptionPane.showMessageDialog(this, data.isEmpty() ? "No shifts found." : data, "Shift Roster", JOptionPane.INFORMATION_MESSAGE);
        });

        return panel;
    }

    // テキストファイルへの保存処理 (診療科)
    private void saveDepartmentToFile(String name, String desc) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DEPT_FILE, true))) {
            pw.println(name + "," + desc);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // テキストファイルの読み込み処理 (診療科)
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

    // テキストファイルへの保存処理 (シフト)
    private void saveShiftToFile(String doc, String shift) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(SHIFT_FILE, true))) {
            pw.println(doc + ":" + shift);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // テキストファイルの読み込み処理 (シフト)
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

    // 動作確認用のmainメソッド
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MedicalManagerFlame().setVisible(true);
        });
    }
}