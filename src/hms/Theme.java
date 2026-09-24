package hms;

import java.awt.Color;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.GridBagLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

/**
 * One visual identity for the whole system.
 *
 * install() is called once from Main, before any window is created. It sets
 * the Nimbus look and feel and overrides its palette, so every screen in
 * every module - admin, manager, doctor and patient - picks up the same
 * colours and fonts without each class having to style itself.
 *
 * Change a colour here and all 24 windows change with it.
 *
 * @author Yousef
 */
public final class Theme {

    // ---------- Palette (the single source of truth for the whole system) ----------
    public static final Color BACKGROUND = new Color(244, 247, 251);   // very light blue-grey
    public static final Color PRIMARY = new Color(38, 120, 160);       // teal-blue
    public static final Color PRIMARY_TEXT = Color.WHITE;
    public static final Color DANGER = new Color(178, 60, 60);         // Log out / Cancel / Delete
    public static final Color TITLE_TEXT = new Color(30, 60, 90);
    public static final Color FIELD_BACKGROUND = Color.WHITE;

    private Theme() {
    }

    /**
     * Installs the shared look and feel. Call once, at start-up, before the
     * first window is built.
     */
    public static void install() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            // Nimbus missing: the default look and feel is used instead.
        }

        // Nimbus reads these keys when it paints each component.
        UIManager.put("control", BACKGROUND);
        UIManager.put("nimbusBase", PRIMARY);
        UIManager.put("nimbusLightBackground", FIELD_BACKGROUND);
        UIManager.put("text", TITLE_TEXT);
        UIManager.put("nimbusSelectionBackground", PRIMARY);
        UIManager.put("Table.alternateRowColor", new Color(235, 241, 247));

        Font base = new Font("Segoe UI", Font.PLAIN, 13);
        for (String key : new String[]{"Label.font", "Button.font", "TextField.font",
            "PasswordField.font", "ComboBox.font", "Table.font", "TableHeader.font",
            "TextArea.font", "Spinner.font", "TabbedPane.font", "OptionPane.font"}) {
            UIManager.put(key, base);
        }
    }

    // ---------- Standard dashboard layout ----------

    /** Every dashboard opens at this size, with buttons of this size. */
    public static final int WINDOW_WIDTH = 760;
    public static final int WINDOW_HEIGHT = 520;
    public static final int BUTTON_WIDTH = 300;
    public static final int BUTTON_HEIGHT = 50;
    public static final int GAP = 20;
    public static final int MARGIN = 30;

    /**
     * Builds the standard menu screen used by every role: a welcome line at
     * the top, then equally sized buttons in a centred column. Using this
     * from each dashboard is what makes the four modules look identical.
     */
    public static void menu(JFrame frame, String welcomeText, JButton... buttons) {
        menu(frame, new JLabel(welcomeText), buttons);
    }

    /**
     * The standard menu screen used by every role's dashboard:
     *
     *   name badge, top left
     *   feature buttons in an aligned two-column grid
     *       (an odd last button is centred on its own row)
     *   Logout on its own, bottom right
     *
     * The LAST button passed is treated as Logout. Because all four
     * dashboards call this one method, the four modules stay identical.
     */
    public static void menu(JFrame frame, JLabel nameLabel, JButton... buttons) {
        JButton logout = buttons.length > 0 ? buttons[buttons.length - 1] : null;
        int featureCount = logout == null ? 0 : buttons.length - 1;

        // --- name badge, top left ---
        nameLabel.setHorizontalAlignment(SwingConstants.LEFT);
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 18f));
        nameLabel.setForeground(TITLE_TEXT);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(nameLabel, BorderLayout.WEST);

        // --- feature buttons: aligned two-column grid ---
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(GAP / 2, GAP / 2, GAP / 2, GAP / 2);
        gc.fill = GridBagConstraints.NONE;

        Dimension size = new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT);
        for (int i = 0; i < featureCount; i++) {
            JButton b = buttons[i];
            b.setPreferredSize(size);
            b.setMinimumSize(size);
            b.setMaximumSize(size);

            boolean lastAndAlone = (i == featureCount - 1) && (featureCount % 2 == 1);
            gc.gridx = lastAndAlone ? 0 : i % 2;
            gc.gridy = i / 2;
            gc.gridwidth = lastAndAlone ? 2 : 1;      // odd one out spans both columns
            grid.add(b, gc);
        }

        // --- logout, bottom right ---
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        if (logout != null) {
            logout.setPreferredSize(new Dimension(BUTTON_WIDTH / 2, BUTTON_HEIGHT));
            footer.add(logout, BorderLayout.EAST);
        }

        JPanel content = new JPanel(new BorderLayout(0, GAP));
        content.setBackground(BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(MARGIN, MARGIN, MARGIN, MARGIN));
        content.add(header, BorderLayout.NORTH);
        content.add(grid, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);

        frame.setContentPane(content);
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setLocationRelativeTo(null);
        apply(frame);
    }

    // ---------- Navigation: one window at a time ----------

    /**
     * Opens {@code to} and hides {@code from}, so only one screen is on
     * display at a time. When the child window closes, the parent comes
     * back - the desktop equivalent of navigating to a page and pressing
     * Back. The child must use DISPOSE_ON_CLOSE, which this sets.
     */
    public static void navigate(final JFrame from, final JFrame to) {
        to.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        to.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                from.setVisible(true);
                from.toFront();
            }
        });
        from.setVisible(false);
        to.setLocationRelativeTo(null);
        to.setVisible(true);
    }

    /** Big heading style, used at the top of a screen. */
    public static void styleTitle(JLabel label) {
        label.setFont(label.getFont().deriveFont(Font.BOLD, 20f));
        label.setForeground(TITLE_TEXT);
    }

    /**
     * Optional extra styling for one window: paints buttons in the palette.
     * Screens that are happy with the global look and feel do not need this.
     */
    public static void apply(JFrame frame) {
        Container content = frame.getContentPane();
        if (content instanceof GradientPanel) {
            whitenLabels(content);
        } else {
            content.setBackground(BACKGROUND);
        }
        styleButtons(content);
    }

    /**
     * Content pane that paints a top-to-bottom teal gradient. A window
     * installs it with setContentPane(new Theme.GradientPanel()) BEFORE
     * building its layout, so the layout is drawn on top of it.
     */
    public static class GradientPanel extends JPanel {

        private static final Color TOP = new Color(20, 70, 110);
        private static final Color BOTTOM = new Color(38, 120, 160);

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setPaint(new GradientPaint(0, 0, TOP, 0, getHeight(), BOTTOM));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    private static void whitenLabels(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JLabel) {
                c.setForeground(Color.WHITE);
                c.setFont(c.getFont().deriveFont(Font.BOLD));
            } else if (c instanceof javax.swing.JScrollPane || c instanceof javax.swing.JTable
                    || c instanceof javax.swing.text.JTextComponent) {
                // white boxes keep their own colours
            } else if (c instanceof Container) {
                whitenLabels((Container) c);
            }
        }
    }

    private static void styleButtons(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JButton) {
                JButton b = (JButton) c;
                String text = b.getText() == null ? "" : b.getText().toLowerCase();
                boolean danger = text.contains("log out") || text.contains("logout")
                        || text.contains("cancel") || text.contains("delete");
                b.setBackground(danger ? DANGER : PRIMARY);
                b.setForeground(PRIMARY_TEXT);
                b.setFont(b.getFont().deriveFont(Font.BOLD, 14f));
                b.setFocusPainted(false);
                b.setContentAreaFilled(false);
                b.setOpaque(true);
                b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            } else if (c instanceof Container) {
                styleButtons((Container) c);
            }
        }
    }
}
