package hms;

import hms.patient.gui.PatientDashboard;
import hms.patient.gui.PatientRegisterGUI;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Front door of the system. Checks credentials through LoginService and
 * opens the dashboard that matches the user's role.
 *
 * Adding a new role's dashboard = one more branch in openDashboard().
 *
 * @author Yousef
 */
public class LoginGUI extends JFrame {

    private final LoginService loginService = new LoginService();

    public LoginGUI() {
        setTitle("APU Medical Centre - Login");
        setSize(380, 290);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel title = new JLabel("Hospital Management System", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register as new patient");

        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panel.add(title, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.add(loginButton);
        buttons.add(registerButton);
        panel.add(buttons, BorderLayout.SOUTH);
        add(panel);

        // Pressing Enter in either field triggers Login
        getRootPane().setDefaultButton(loginButton);

        registerButton.addActionListener(e -> new PatientRegisterGUI(loginService, this).setVisible(true));

        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both username and password.",
                        "Login", JOptionPane.WARNING_MESSAGE);
                return;
            }
            user u = loginService.login(username, password);
            if (u == null) {
                JOptionPane.showMessageDialog(this, "Incorrect username or password.",
                        "Login failed", JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
                return;
            }
            openDashboard(u);
        });
    }

    /**
     * Polymorphic dispatch on the concrete subclass built by
     * UserFileHandler: each role gets its own dashboard.
     */
    private void openDashboard(user u) {
        JFrame dashboard;
        if (u instanceof Patient) {
            dashboard = new PatientDashboard((Patient) u, loginService);
        } else if (u instanceof manager) {
            dashboard = new ManagerGUI((manager) u);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Logged in as " + u.getName() + " (" + u.getRole() + ").\n"
                    + "The " + u.getRole() + " dashboard is not built yet.",
                    "HMS", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        dashboard.setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginGUI().setVisible(true));
    }
}
