package hms.patient.gui;

import hms.patient.*;

import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

/**
 * Small Swing helpers shared by the patient forms, so each form only
 * contains its own layout and handlers.
 *
 * @author Yousef
 */
final class FormUtil {

    private FormUtil() {
    }

    /** Callback for askDateAndSlot. */
    interface DateTimeChosen {
        void accept(LocalDate date, LocalTime time);
    }

    static void styleTitle(JLabel label) {
        label.setFont(label.getFont().deriveFont(Font.BOLD, 18f));
    }

    static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "HMS", JOptionPane.INFORMATION_MESSAGE);
    }

    static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "HMS", JOptionPane.ERROR_MESSAGE);
    }

    /** Table model whose cells cannot be edited by the user. */
    static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** Turns a plain JSpinner (from the designer) into a yyyy-MM-dd date picker. */
    static void makeDateSpinner(JSpinner spinner, LocalDate initial) {
        Date start = Date.from(initial.atStartOfDay(ZoneId.systemDefault()).toInstant());
        spinner.setModel(new SpinnerDateModel(start, null, null, Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
    }

    static LocalDate toLocalDate(JSpinner spinner) {
        Date d = (Date) spinner.getValue();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    static String doctorLabel(Map<String, String> doctors, String doctorId) {
        String name = doctors.get(doctorId);
        return name == null ? doctorId : name + " (" + doctorId + ")";
    }

    /** Dialog: pick a date, check the doctor's free slots, choose one. */
    static void askDateAndSlot(Component parent, AppointmentService service, String doctorId,
                               LocalDate startDate, DateTimeChosen onChosen) {
        JSpinner dateSpinner = new JSpinner();
        makeDateSpinner(dateSpinner, startDate);
        JComboBox<LocalTime> slotBox = new JComboBox<>();
        JButton checkButton = new JButton("Show available slots");
        checkButton.addActionListener(e -> {
            slotBox.removeAllItems();
            for (LocalTime t : service.getAvailableSlots(doctorId, toLocalDate(dateSpinner))) {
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

        int result = JOptionPane.showConfirmDialog(parent, form, "Reschedule",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            LocalTime slot = (LocalTime) slotBox.getSelectedItem();
            if (slot == null) {
                error(parent, "Click \"Show available slots\" and choose one.");
                return;
            }
            onChosen.accept(toLocalDate(dateSpinner), slot);
        }
    }
}
