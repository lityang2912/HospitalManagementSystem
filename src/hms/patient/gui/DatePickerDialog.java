package hms.patient.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * A small pop-up calendar (pure Swing, no external library) that lets the
 * user click a day instead of typing a date. Days before {@code minDate}
 * are shown greyed out and cannot be chosen, so "booking in the past" is
 * impossible from the GUI.
 *
 * Usage:  LocalDate d = DatePickerDialog.pick(parentComponent, initial, minDate);
 * Returns null if the user closed the dialog without choosing.
 *
 * @author Yousef
 */
public class DatePickerDialog extends JDialog {

    private static final String[] DAY_HEADERS = {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};

    private final LocalDate minDate;
    private YearMonth shownMonth;
    private LocalDate selected;

    private final JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
    private static final java.awt.Dimension DAY_SIZE = new java.awt.Dimension(40, 32);

    private final JPanel daysPanel = new JPanel(new GridLayout(0, 7, 4, 4));

    public static LocalDate pick(Component parent, LocalDate initial, LocalDate minDate) {
        Window owner = parent == null ? null : javax.swing.SwingUtilities.getWindowAncestor(parent);
        DatePickerDialog dialog = new DatePickerDialog(owner, initial, minDate);
        dialog.setVisible(true);          // modal: blocks until closed
        return dialog.selected;
    }

    private DatePickerDialog(Window owner, LocalDate initial, LocalDate minDate) {
        super(owner, "Choose a date", ModalityType.APPLICATION_MODAL);
        this.minDate = minDate;
        this.shownMonth = YearMonth.from(initial);

        JButton prev = new JButton("▲");
        JButton next = new JButton("▼");
        prev.addActionListener(e -> showMonth(shownMonth.minusMonths(1)));
        next.addActionListener(e -> showMonth(shownMonth.plusMonths(1)));
        monthLabel.setFont(monthLabel.getFont().deriveFont(Font.BOLD, 15f));
        monthLabel.setForeground(FormUtil.TITLE_TEXT);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(prev, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(next, BorderLayout.EAST);

        daysPanel.setOpaque(false);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBackground(FormUtil.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(header, BorderLayout.NORTH);
        content.add(daysPanel, BorderLayout.CENTER);
        setContentPane(content);

        showMonth(shownMonth);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void showMonth(YearMonth month) {
        shownMonth = month;
        monthLabel.setText(month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + month.getYear());
        daysPanel.removeAll();

        for (String h : DAY_HEADERS) {
            JLabel l = new JLabel(h, SwingConstants.CENTER);
            l.setFont(l.getFont().deriveFont(Font.BOLD));
            l.setPreferredSize(DAY_SIZE);
            daysPanel.add(l);
        }

        // Blank cells before the 1st (Sunday-first grid)
        int leading = month.atDay(1).getDayOfWeek().getValue() % 7;   // Sunday -> 0
        for (int i = 0; i < leading; i++) {
            JLabel blank = new JLabel("");
            blank.setPreferredSize(DAY_SIZE);
            daysPanel.add(blank);
        }

        LocalDate today = LocalDate.now();
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate date = month.atDay(day);
            JButton b = new JButton(String.valueOf(day));
            // Fixed square cells: without this the layout can squeeze a
            // button until Swing replaces the day number with an ellipsis.
            b.setPreferredSize(DAY_SIZE);
            b.setMinimumSize(DAY_SIZE);
            b.setMargin(new java.awt.Insets(2, 2, 2, 2));
            b.setFocusPainted(false);
            if (date.isBefore(minDate)) {
                b.setEnabled(false);                       // past: greyed out
            } else {
                b.setContentAreaFilled(false);
                b.setOpaque(true);
                b.setBackground(date.equals(today) ? FormUtil.PRIMARY : Color.WHITE);
                b.setForeground(date.equals(today) ? Color.WHITE : Color.BLACK);
                b.addActionListener(e -> {
                    selected = date;
                    dispose();
                });
            }
            daysPanel.add(b);
        }

        // Pad to a full 6 rows so the dialog does not resize between months
        while (daysPanel.getComponentCount() < 7 * 7) {
            JLabel pad = new JLabel("");
            pad.setPreferredSize(DAY_SIZE);
            daysPanel.add(pad);
        }
        daysPanel.revalidate();
        daysPanel.repaint();
        pack();
    }
}
