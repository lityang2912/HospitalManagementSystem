package hms.patient.gui;

import hms.patient.*;

import hms.LoginService;
import hms.Patient;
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

/**
 * Self-registration form for new patients. On success the patient is
 * logged in straight away and taken to their dashboard.
 *
 * Validation and ID generation live in LoginService; this class only
 * collects input and shows the result.
 *
 * @author Yousef
 */
public class PatientRegisterGUI extends JFrame {

    private final LoginService loginService;
    private final JFrame loginWindow;

    /**
     * @param loginService the login screen's service, so the new account is
     *                     visible to it without reloading the file
     * @param loginWindow  the login window to close on success
     */
    public PatientRegisterGUI(LoginService loginService, JFrame loginWindow) {
        this.loginService = loginService;
        this.loginWindow = loginWindow;

        setTitle("New Patient Registration");
        setSize(400, 320);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(loginWindow);
        setResizable(false);

        JLabel title = new JLabel("Create your patient account", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));

        JTextField nameField = new JTextField();
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmField = new JPasswordField();

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.add(new JLabel("Full name:"));
        form.add(nameField);
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);
        form.add(new JLabel("Confirm password:"));
        form.add(confirmField);

        JButton registerButton = new JButton("Register");
        JButton cancelButton = new JButton("Cancel");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancelButton);
        buttons.add(registerButton);

        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panel.add(title, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        add(panel);
        getRootPane().setDefaultButton(registerButton);

        cancelButton.addActionListener(e -> dispose());

        registerButton.addActionListener(e -> {
            String password = new String(passwordField.getPassword());
            String confirm = new String(confirmField.getPassword());
            if (!password.equals(confirm)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match.",
                        "Registration", JOptionPane.ERROR_MESSAGE);
                confirmField.setText("");
                return;
            }
            try {
                Patient patient = loginService.registerPatient(
                        usernameField.getText(), password, nameField.getText());
                JOptionPane.showMessageDialog(this,
                        "Welcome, " + patient.getName() + "!\nYour patient ID is " + patient.getUserId()
                        + ".\nYou are now logged in.",
                        "Registration successful", JOptionPane.INFORMATION_MESSAGE);
                new PatientDashboard(patient, loginService).setVisible(true);
                loginWindow.dispose();
                dispose();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Registration", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
