package hms.patient;

import hms.LoginGUI;
import hms.LoginService;
import hms.Patient;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Patient dashboard: one window with a tab per patient feature.
 *
 * The GUI never touches files or business rules directly. Every action
 * goes through a service; if the service throws IllegalArgumentException
 * the message is shown to the patient in a dialog. That keeps all rules in
 * one place and makes the GUI purely about layout and events.
 *
 * @author Yousef
 */
public class PatientGUI extends JFrame {

    private final Patient currentPatient;
    private final AppointmentService appointmentService;
    private final BillingService billingService;
    private final FeedbackService feedbackService;
    private final Map<String, String> doctors;
    private final LoginService loginService;

    // Components that other tabs need to refresh
    private final DefaultTableModel appointmentsModel = readOnlyModel(
            "ID", "Doctor", "Date", "Time", "Status");
    private final DefaultTableModel historyModel = readOnlyModel(
            "ID", "Doctor", "Date", "Time", "Status", "Prescription");
    private final DefaultTableModel billingModel = readOnlyModel(
            "Bill ID", "Appointment", "Amount (RM)", "Paid on");
    private final DefaultTableModel feedbackModel = readOnlyModel(
            "ID", "Appointment", "Rating", "Comment", "Date");
    private final JComboBox<String> feedbackApptBox = new JComboBox<>();
    private final JLabel upcomingLabel = new JLabel();
    private final JTabbedPane tabs = new JTabbedPane();

    /**
     * @param patient      the logged-in patient
     * @param loginService the session's login service, so profile edits can be
     *                     saved back to users.txt
     */
    public PatientGUI(Patient patient, LoginService loginService) {
        this.currentPatient = patient;
        this.loginService = loginService;
        this.appointmentService = new AppointmentService();
        this.billingService = new BillingService();
        this.feedbackService = new FeedbackService();
        this.doctors = DoctorDirectory.loadDoctors();

        setTitle("Patient Dashboard - " + patient.getName());
        setSize(820, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabs.addTab("Dashboard", buildDashboardTab());
        tabs.addTab("Book Appointment", buildBookTab());
        tabs.addTab("My Appointments", buildAppointmentsTab());
        tabs.addTab("Medical History", buildHistoryTab());
        tabs.addTab("Billing", buildBillingTab());
        tabs.addTab("Feedback", buildFeedbackTab());
        tabs.addTab("Profile", buildProfileTab());
        add(tabs);

        refreshAll();
    }

    // =====================================================================
    // Tabs
    // =====================================================================

    private JPanel buildDashboardTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel welcome = new JLabel("Welcome, " + currentPatient.getName(), SwingConstants.CENTER);
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 22f));
        JLabel id = new JLabel("Patient ID: " + currentPatient.getUserId(), SwingConstants.CENTER);
        upcomingLabel.setHorizontalAlignment(SwingConstants.CENTER);
        upcomingLabel.setFont(upcomingLabel.getFont().deriveFont(15f));

        JPanel header = new JPanel(new GridLayout(3, 1, 0, 6));
        header.add(welcome);
        header.add(id);
        header.add(upcomingLabel);

        // One button per feature, same style as the Manager dashboard.
        // Each button just switches to the matching tab (index = tab order).
        JPanel buttons = new JPanel(new GridLayout(3, 2, 15, 15));
        buttons.add(navButton("Book Appointment", 1));
        buttons.add(navButton("My Appointments", 2));
        buttons.add(navButton("Medical History", 3));
        buttons.add(navButton("Billing", 4));
        buttons.add(navButton("Give Feedback", 5));
        buttons.add(navButton("Edit Profile", 6));

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(logoutButton.getFont().deriveFont(Font.BOLD, 14f));
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginGUI().setVisible(true);
        });

        panel.add(header, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.CENTER);
        panel.add(logoutButton, BorderLayout.SOUTH);
        return panel;
    }

    /** A large dashboard button that opens the tab at the given index. */
    private JButton navButton(String label, int tabIndex) {
        JButton button = new JButton(label);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 14f));
        button.addActionListener(e -> tabs.setSelectedIndex(tabIndex));
        return button;
    }

    private JPanel buildBookTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JComboBox<String> doctorBox = new JComboBox<>();
        for (Map.Entry<String, String> d : doctors.entrySet()) {
            doctorBox.addItem(d.getKey() + " - " + d.getValue());
        }
        JSpinner dateSpinner = dateSpinner(LocalDate.now().plusDays(1));
        JComboBox<LocalTime> slotBox = new JComboBox<>();
        JButton checkButton = new JButton("Show available slots");
        JButton bookButton = new JButton("Book & Pay RM " + String.format("%.2f", BillingService.CONSULTATION_RATE));
        bookButton.setEnabled(false);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.add(new JLabel("Doctor:"));
        form.add(doctorBox);
        form.add(new JLabel("Date:"));
        form.add(dateSpinner);
        form.add(new JLabel(""));
        form.add(checkButton);
        form.add(new JLabel("Available slot:"));
        form.add(slotBox);

        checkButton.addActionListener(e -> {
            String doctorId = selectedDoctorId(doctorBox);
            if (doctorId == null) {
                showError("No doctors found. Ask an administrator to register doctors first.");
                return;
            }
            slotBox.removeAllItems();
            List<LocalTime> slots = appointmentService.getAvailableSlots(doctorId, toLocalDate(dateSpinner));
            for (LocalTime t : slots) {
                slotBox.addItem(t);
            }
            bookButton.setEnabled(!slots.isEmpty());
            if (slots.isEmpty()) {
                showInfo("No free slots with this doctor on that date.");
            }
        });

        bookButton.addActionListener(e -> {
            String doctorId = selectedDoctorId(doctorBox);
            LocalTime slot = (LocalTime) slotBox.getSelectedItem();
            if (doctorId == null || slot == null) {
                showError("Please choose a doctor, date and slot first.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Book " + doctors.get(doctorId) + " on " + toLocalDate(dateSpinner) + " at " + slot
                    + "\nand pay RM " + String.format("%.2f", BillingService.CONSULTATION_RATE) + " now?",
                    "Confirm booking", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                Appointment appt = appointmentService.book(
                        currentPatient.getUserId(), doctorId, toLocalDate(dateSpinner), slot);
                Billing bill = billingService.payForAppointment(appt);
                showInfo("Booked!\n\n" + appt + "\n" + bill);
                slotBox.removeAllItems();
                bookButton.setEnabled(false);
                refreshAll();
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(bookButton, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildAppointmentsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTable table = new JTable(appointmentsModel);
        JButton rescheduleButton = new JButton("Reschedule selected");
        JButton cancelButton = new JButton("Cancel selected");
        JButton refreshButton = new JButton("Refresh");

        rescheduleButton.addActionListener(e -> {
            String id = selectedId(table);
            if (id == null) {
                showError("Select an appointment first.");
                return;
            }
            Appointment appt = appointmentService.findById(id);
            if (!appt.canBeModified()) {
                showError("This appointment can no longer be changed (must be BOOKED and more than "
                        + Appointment.MODIFY_NOTICE_HOURS + " hours away).");
                return;
            }
            askDateAndSlot(appt.getDoctorId(), appt.getDate(), (newDate, newTime) -> {
                try {
                    appointmentService.reschedule(id, newDate, newTime);
                    showInfo("Rescheduled to " + newDate + " " + newTime);
                    refreshAll();
                } catch (IllegalArgumentException ex) {
                    showError(ex.getMessage());
                }
            });
        });

        cancelButton.addActionListener(e -> {
            String id = selectedId(table);
            if (id == null) {
                showError("Select an appointment first.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Cancel appointment " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                appointmentService.cancel(id);
                showInfo("Appointment " + id + " cancelled.");
                refreshAll();
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        refreshButton.addActionListener(e -> refreshAll());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(refreshButton);
        buttons.add(rescheduleButton);
        buttons.add(cancelButton);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel note = new JLabel("Past consultations. Prescriptions will appear once the doctor module records them.");
        panel.add(note, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(historyModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBillingTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("All bills are paid at the time of booking."), BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(billingModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildFeedbackTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JSpinner ratingSpinner = new JSpinner(
                new SpinnerNumberModel(Feedback.MAX_RATING, Feedback.MIN_RATING, Feedback.MAX_RATING, 1));
        JTextArea commentArea = new JTextArea(3, 30);
        commentArea.setLineWrap(true);
        JButton submitButton = new JButton("Submit feedback");

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.add(new JLabel("Consultation to rate:"));
        form.add(feedbackApptBox);
        form.add(new JLabel("Rating (" + Feedback.MIN_RATING + "-" + Feedback.MAX_RATING + "):"));
        form.add(ratingSpinner);
        form.add(new JLabel("Comment:"));
        form.add(new JScrollPane(commentArea));

        submitButton.addActionListener(e -> {
            String selected = (String) feedbackApptBox.getSelectedItem();
            if (selected == null) {
                showError("You have no consultations waiting for feedback.");
                return;
            }
            String apptId = selected.split(" ")[0];
            try {
                Feedback fb = feedbackService.submit(
                        appointmentService.findById(apptId),
                        (Integer) ratingSpinner.getValue(),
                        commentArea.getText());
                showInfo("Thank you!\n\n" + fb);
                commentArea.setText("");
                refreshAll();
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.add(form, BorderLayout.CENTER);
        top.add(submitButton, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(feedbackModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildProfileTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField usernameField = new JTextField(currentPatient.getUsername());
        JPasswordField passwordField = new JPasswordField(currentPatient.getPassword());
        JTextField nameField = new JTextField(currentPatient.getName());
        JButton saveButton = new JButton("Save");

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);
        form.add(new JLabel("Name:"));
        form.add(nameField);

        saveButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String name = nameField.getText().trim();
            if (username.isEmpty() || password.isEmpty() || name.isEmpty()) {
                showError("Username, password and name cannot be empty.");
                return;
            }
            currentPatient.setUsername(username);
            currentPatient.setPassword(password);
            currentPatient.setName(name);
            setTitle("Patient Dashboard - " + name);
            loginService.saveAll();
            showInfo("Profile saved.");
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(saveButton, BorderLayout.SOUTH);
        return panel;
    }

    // =====================================================================
    // Refresh: pull fresh data from the services into every table
    // =====================================================================

    private void refreshAll() {
        List<Appointment> mine = appointmentService.getAppointmentsForPatient(currentPatient.getUserId());

        appointmentsModel.setRowCount(0);
        historyModel.setRowCount(0);
        feedbackApptBox.removeAllItems();
        int upcoming = 0;
        for (Appointment a : mine) {
            String doctor = doctorLabel(a.getDoctorId());
            appointmentsModel.addRow(new Object[]{
                a.getAppointmentId(), doctor, a.getDate(), a.getTime(), a.getStatus()});
            if (a.getStatus().equals(Appointment.COMPLETED)
                    || (a.getStatus().equals(Appointment.BOOKED) && a.hasOccurred())) {
                historyModel.addRow(new Object[]{
                    a.getAppointmentId(), doctor, a.getDate(), a.getTime(), a.getStatus(), "-"});
            }
            if (a.getStatus().equals(Appointment.BOOKED) && !a.hasOccurred()) {
                upcoming++;
            }
            if (feedbackService.canGiveFeedback(a)) {
                feedbackApptBox.addItem(a.getAppointmentId() + " - " + doctor + " on " + a.getDate());
            }
        }
        upcomingLabel.setText("You have " + upcoming + " upcoming appointment" + (upcoming == 1 ? "" : "s") + ".");

        billingModel.setRowCount(0);
        for (Billing b : billingService.getBillsForAppointments(mine)) {
            billingModel.addRow(new Object[]{
                b.getBillingId(), b.getAppointmentId(), String.format("%.2f", b.getAmount()), b.getPaymentDate()});
        }

        feedbackModel.setRowCount(0);
        for (Feedback f : feedbackService.getFeedbackForAppointments(mine)) {
            feedbackModel.addRow(new Object[]{
                f.getFeedbackId(), f.getAppointmentId(), f.getRating() + "/" + Feedback.MAX_RATING,
                f.getComment(), f.getFeedbackDate()});
        }
    }

    // =====================================================================
    // Small helpers
    // =====================================================================

    /** Callback used by the reschedule dialog. */
    private interface DateTimeChosen {
        void accept(LocalDate date, LocalTime time);
    }

    /** Dialog: pick a date, check free slots for that doctor, choose one. */
    private void askDateAndSlot(String doctorId, LocalDate startDate, DateTimeChosen onChosen) {
        JSpinner dateSpinner = dateSpinner(startDate);
        JComboBox<LocalTime> slotBox = new JComboBox<>();
        JButton checkButton = new JButton("Show available slots");
        checkButton.addActionListener(e -> {
            slotBox.removeAllItems();
            for (LocalTime t : appointmentService.getAvailableSlots(doctorId, toLocalDate(dateSpinner))) {
                slotBox.addItem(t);
            }
        });

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.add(new JLabel("New date:"));
        form.add(dateSpinner);
        form.add(new JLabel(""));
        form.add(checkButton);
        form.add(new JLabel("New slot:"));
        form.add(slotBox);

        int result = JOptionPane.showConfirmDialog(this, form, "Reschedule",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            LocalTime slot = (LocalTime) slotBox.getSelectedItem();
            if (slot == null) {
                showError("Click \"Show available slots\" and choose one.");
                return;
            }
            onChosen.accept(toLocalDate(dateSpinner), slot);
        }
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static JSpinner dateSpinner(LocalDate initial) {
        Date start = Date.from(initial.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(new SpinnerDateModel(start, null, null, java.util.Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
        return spinner;
    }

    private static LocalDate toLocalDate(JSpinner spinner) {
        Date d = (Date) spinner.getValue();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static String selectedDoctorId(JComboBox<String> box) {
        String item = (String) box.getSelectedItem();
        return item == null ? null : item.split(" ")[0];
    }

    private static String selectedId(JTable table) {
        int row = table.getSelectedRow();
        return row < 0 ? null : (String) table.getValueAt(row, 0);
    }

    private String doctorLabel(String doctorId) {
        String name = doctors.get(doctorId);
        return name == null ? doctorId : name + " (" + doctorId + ")";
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "HMS", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "HMS", JOptionPane.ERROR_MESSAGE);
    }

    /** Test launcher for this module only: skips the login screen and opens as P001. */
    public static void main(String[] args) {
        LoginService loginService = new LoginService();
        Patient testPatient = (Patient) loginService.login("patient1", "sarah5528");
        javax.swing.SwingUtilities.invokeLater(() -> new PatientGUI(testPatient, loginService).setVisible(true));
    }
}
