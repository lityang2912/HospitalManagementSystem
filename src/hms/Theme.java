package hms;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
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
