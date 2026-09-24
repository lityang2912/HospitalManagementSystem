package hms.patient.gui;

import hms.patient.Appointment;
import hms.patient.AppointmentService;
import hms.patient.DoctorDirectory;

import hms.Patient;
import hms.patient.*;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;


/**
 * My Appointments screen (designed in the NetBeans GUI Builder). Layout lives
 * in initComponents(); all behaviour is wired after it and goes through the
 * services, so this class holds no business rules.
 *
 * @author Yousef
 */
public class AppointmentsForm extends javax.swing.JFrame {


    private final Patient currentPatient;
    private final AppointmentService appointmentService;
    private final Map<String, String> doctors = DoctorDirectory.loadDoctors();
    private final DefaultTableModel model = FormUtil.readOnlyModel("ID", "Doctor", "Date", "Time", "Status");

    public AppointmentsForm(Patient patient, AppointmentService appointmentService) {
        this.currentPatient = patient;
        this.appointmentService = appointmentService;
        initComponents();
        setLocationRelativeTo(null);
        FormUtil.styleTitle(titleLabel);
        FormUtil.applyTheme(this);
        appointmentsTable.setModel(model);

        refreshButton.addActionListener(e -> {
            appointmentService.reload();     // pick up changes made by other modules
            refresh();
        });
        rescheduleButton.addActionListener(e -> reschedule());
        cancelButton.addActionListener(e -> cancel());
        backButton.addActionListener(e -> dispose());
        refresh();
    }

    private void refresh() {
        model.setRowCount(0);
        for (Appointment a : appointmentService.getAppointmentsForPatient(currentPatient.getId())) {
            model.addRow(new Object[]{a.getAppointmentId(), FormUtil.doctorLabel(doctors, a.getDoctorId()),
                a.getDate(), a.getTime(), a.getStatus()});
        }
    }

    private String selectedId() {
        int row = appointmentsTable.getSelectedRow();
        return row < 0 ? null : (String) model.getValueAt(row, 0);
    }

    private void reschedule() {
        String id = selectedId();
        if (id == null) {
            FormUtil.warn(this, "Nothing selected", "Click an appointment in the table first, then Reschedule.");
            return;
        }
        Appointment appt = appointmentService.findById(id);
        if (!appt.canBeModified()) {
            FormUtil.error(this, "Cannot reschedule", explainNotModifiable(appt));
            return;
        }
        FormUtil.askDateAndSlot(this, appointmentService, appt.getDoctorId(), appt.getDate(), (newDate, newTime) -> {
            try {
                appointmentService.reschedule(id, newDate, newTime);
                FormUtil.info(this, "Appointment " + id + " moved to " + newDate + " at " + newTime + ".");
                refresh();
            } catch (IllegalArgumentException ex) {
                FormUtil.error(this, "Cannot reschedule", ex.getMessage());
            }
        });
    }

    private void cancel() {
        String id = selectedId();
        if (id == null) {
            FormUtil.warn(this, "Nothing selected", "Click an appointment in the table first, then Cancel.");
            return;
        }
        Appointment appt = appointmentService.findById(id);
        if (!appt.canBeModified()) {
            FormUtil.error(this, "Cannot cancel", explainNotModifiable(appt));
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel appointment " + id + " on " + appt.getDate() + " at " + appt.getTime() + "?\n"
                + "The consultation fee is not refunded.",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            appointmentService.cancel(id);
            FormUtil.info(this, "Appointment " + id + " has been cancelled.");
            refresh();
        } catch (IllegalArgumentException ex) {
            FormUtil.error(this, "Cannot cancel", ex.getMessage());
        }
    }

    /** Turns the 24-hour / status rule into a sentence the patient understands. */
    private String explainNotModifiable(Appointment a) {
        if (a.getStatus().equals(Appointment.CANCELLED)) {
            return "Appointment " + a.getAppointmentId() + " is already cancelled.";
        }
        if (a.getStatus().equals(Appointment.COMPLETED)) {
            return "Appointment " + a.getAppointmentId() + " has already taken place.";
        }
        return "Appointment " + a.getAppointmentId() + " is on " + a.getDate() + " at " + a.getTime()
                + ".\nChanges must be made more than " + Appointment.MODIFY_NOTICE_HOURS
                + " hours in advance.";
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        titleLabel = new javax.swing.JLabel();
        appointmentsTableScroll = new javax.swing.JScrollPane();
        appointmentsTable = new javax.swing.JTable();
        refreshButton = new javax.swing.JButton();
        rescheduleButton = new javax.swing.JButton();
        cancelButton = new javax.swing.JButton();
        backButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("My Appointments");

        titleLabel.setText("My Appointments");
        titleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        appointmentsTableScroll.setViewportView(appointmentsTable);

        refreshButton.setText("Refresh");

        rescheduleButton.setText("Reschedule selected");

        cancelButton.setText("Cancel selected");

        backButton.setText("Back to Dashboard");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 560, Short.MAX_VALUE)
                    .addComponent(appointmentsTableScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 560, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(refreshButton, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addComponent(rescheduleButton, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addComponent(cancelButton, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addComponent(backButton, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)))
                .addGap(30, 30, 30))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(appointmentsTableScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(refreshButton, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(rescheduleButton, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cancelButton, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(backButton, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable appointmentsTable;
    private javax.swing.JScrollPane appointmentsTableScroll;
    private javax.swing.JButton backButton;
    private javax.swing.JButton cancelButton;
    private javax.swing.JButton refreshButton;
    private javax.swing.JButton rescheduleButton;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables
}
