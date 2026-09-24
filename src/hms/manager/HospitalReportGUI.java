/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.manager;

import hms.Doctor;

/**
 *
 * @author hi6to
 */
import javax.swing.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class HospitalReportGUI extends JFrame {

    private JTextArea reportArea;

    public HospitalReportGUI() {

        setTitle("Hospital Reports");
        setSize(650, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);

        JLabel titleLabel =
                new JLabel("Hospital Reports");

        titleLabel.setBounds(270, 20, 150, 30);

        reportArea = new JTextArea();
        reportArea.setEditable(false);

        JScrollPane scrollPane =
                new JScrollPane(reportArea);

        scrollPane.setBounds(40, 70, 560, 350);

        JButton refreshButton =
                new JButton("Refresh");

        refreshButton.setBounds(180, 450, 120, 40);

        JButton closeButton =
                new JButton("Close");

        closeButton.setBounds(340, 450, 120, 40);

        refreshButton.addActionListener(e -> {
            loadReport();
        });

        closeButton.addActionListener(e -> {
            dispose();
        });

        panel.add(titleLabel);
        panel.add(scrollPane);
        panel.add(refreshButton);
        panel.add(closeButton);

        add(panel);

        loadReport();
    }

    private void loadReport() {

        int departmentCount =
                countLines("data/departments.txt");

        int shiftCount =
                countLines("data/doctor_shifts.txt");

        StringBuilder report =
                new StringBuilder();

        report.append("===== HOSPITAL REPORT =====\n\n");

        report.append("Total Departments: ")
                .append(departmentCount)
                .append("\n");

        report.append("Total Doctor Shifts: ")
                .append(shiftCount)
                .append("\n\n");

        report.append("===== DEPARTMENTS =====\n");

        readFile(
                "data/departments.txt",
                report
        );

        report.append("\n===== DOCTOR SHIFTS =====\n");

        readFile(
                "data/doctor_shifts.txt",
                report
        );

        reportArea.setText(
                report.toString()
        );
    }

    private int countLines(String filePath) {

        int count = 0;

        try (
                BufferedReader reader =
                        new BufferedReader(
                                new FileReader(filePath)
                        )
        ) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (!line.trim().isEmpty()) {
                    count++;
                }
            }

        } catch (IOException e) {

            return 0;
        }

        return count;
    }

    private void readFile(
            String filePath,
            StringBuilder report) {

        try (
                BufferedReader reader =
                        new BufferedReader(
                                new FileReader(filePath)
                        )
        ) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (!line.trim().isEmpty()) {

                    report.append(line)
                            .append("\n");
                }
            }

        } catch (IOException e) {

            report.append(
                    "No data available.\n"
            );
        }
    }
}
