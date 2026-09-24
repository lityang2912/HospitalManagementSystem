package hms.doctor;

import hms.Doctor;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PrescriptionGUI extends JFrame {

    private Doctor currentDoctor;

    private JTextField patientIdField;
    private JTextField medicineField;
    private JTextField dosageField;
    private JTextField dateField;

    public PrescriptionGUI(Doctor currentDoctor) {

        this.currentDoctor = currentDoctor;

        setTitle("Medication Prescription");
        setSize(620, 460);          // same size for every child screen
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

        panel.add(new JLabel("Patient ID:"));
        patientIdField = new JTextField();
        panel.add(patientIdField);

        panel.add(new JLabel("Medicine:"));
        medicineField = new JTextField();
        panel.add(medicineField);

        panel.add(new JLabel("Dosage:"));
        dosageField = new JTextField();
        panel.add(dosageField);

        panel.add(new JLabel("Date:"));

        String today = new SimpleDateFormat("yyyy-MM-dd")
                .format(new Date());

        dateField = new JTextField(today);
        dateField.setEditable(false);
        panel.add(dateField);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> savePrescription());

        cancelButton.addActionListener(e -> dispose());

        panel.add(saveButton);
        panel.add(cancelButton);

        add(panel);
        setMinimumSize(getPreferredSize());
    }

    private void savePrescription() {

        String patientId = patientIdField.getText().trim();
        String medicine = medicineField.getText().trim();
        String dosage = dosageField.getText().trim();
        String date = dateField.getText().trim();

        if (patientId.isEmpty() || medicine.isEmpty() || dosage.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String prescriptionId =
                PrescriptionFileHandler.generateNextPrescriptionId();

        Prescription prescription = new Prescription(
                prescriptionId,
                patientId,
                currentDoctor.getId(),
                medicine,
                dosage,
                date
        );

        boolean saved =
                PrescriptionFileHandler.savePrescription(prescription);

        if (saved) {

            JOptionPane.showMessageDialog(
                    this,
                    "Prescription saved successfully.\nPrescription ID: "
                    + prescriptionId
            );

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to save prescription.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
