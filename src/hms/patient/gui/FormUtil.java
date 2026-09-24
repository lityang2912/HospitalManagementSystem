package hms.patient.gui;

import hms.patient.AppointmentService;

import hms.Theme;
import hms.patient.*;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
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
import javax.swing.JFrame;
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
public final class FormUtil {

    private FormUtil() {
    }

    /** Callback for askDateAndSlot. */
    interface DateTimeChosen {
        void accept(LocalDate date, LocalTime time);
    }

    // ---------- Theme (change the palette here and every form follows) ----------

    static final Color BACKGROUND = Theme.BACKGROUND;
    static final Color PRIMARY = Theme.PRIMARY;
    static final Color PRIMARY_TEXT = Color.WHITE;
    static final Color DANGER = Theme.DANGER;
    static final Color TITLE_TEXT = Theme.TITLE_TEXT;

    public static void styleTitle(JLabel label) {
        Theme.styleTitle(label);
    }

    /**
     * Content pane that paints a top-to-bottom teal gradient. A form installs
     * it with setContentPane(new FormUtil.GradientPanel()) BEFORE
     * initComponents(), so the designer's layout is built on top of it.
     */
    /** Kept for compatibility: the real one lives in hms.Theme. */
    public static class GradientPanel extends Theme.GradientPanel {
    }

    /**
     * Styles every button in the frame. On a GradientPanel the labels are
     * made white (and bold) so they stay readable on the dark background.
     */
    public static void applyTheme(JFrame frame) {
        Theme.apply(frame);
    }

    private static void whitenLabels(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JLabel) {
                c.setForeground(Color.WHITE);
                c.setFont(c.getFont().deriveFont(Font.BOLD));
            } else if (c instanceof javax.swing.JScrollPane || c instanceof javax.swing.JTable
                    || c instanceof javax.swing.text.JTextComponent) {
                continue;                                   // white boxes keep their own colours
            } else if (c instanceof Container) {
                whitenLabels((Container) c);
            }
        }
    }

    private static void styleButtons(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JButton) {
                JButton b = (JButton) c;
                String text = b.getText().toLowerCase();
                boolean danger = text.contains("log out") || text.contains("cancel");
                b.setBackground(danger ? DANGER : PRIMARY);
                b.setForeground(PRIMARY_TEXT);
                b.setFont(b.getFont().deriveFont(Font.BOLD, 14f));
                b.setFocusPainted(false);
                b.setContentAreaFilled(false);   // Windows look-and-feel ignores background otherwise
                b.setOpaque(true);
                b.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
            } else if (c instanceof Container) {
                styleButtons((Container) c);
            }
        }
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "HMS", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String message) {
        error(parent, "Error", message);
    }

    /** Error dialog with a title that says WHAT failed, e.g. "Booking failed". */
    public static void error(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    /** Warning dialog for "you need to do something first" situations. */
    public static void warn(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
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
        final LocalDate[] chosenDate = {startDate};
        JButton dateButton = new JButton(startDate.toString());
        JComboBox<LocalTime> slotBox = new JComboBox<>();

        Runnable loadSlots = () -> {
            slotBox.removeAllItems();
            for (LocalTime t : service.getAvailableSlots(doctorId, chosenDate[0])) {
                slotBox.addItem(t);
            }
        };
        dateButton.addActionListener(e -> {
            LocalDate d = DatePickerDialog.pick(parent, chosenDate[0], LocalDate.now());
            if (d != null) {
                chosenDate[0] = d;
                dateButton.setText(d.toString());
                loadSlots.run();
            }
        });
        loadSlots.run();

        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.add(new JLabel("New date (click to change):"));
        form.add(dateButton);
        form.add(new JLabel("New slot:"));
        form.add(slotBox);

        int result = JOptionPane.showConfirmDialog(parent, form, "Reschedule",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            LocalTime slot = (LocalTime) slotBox.getSelectedItem();
            if (slot == null) {
                warn(parent, "No slot chosen", "No free slots on " + chosenDate[0] + ". Pick another date.");
                return;
            }
            onChosen.accept(chosenDate[0], slot);
        }
    }
}
