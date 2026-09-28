package hms;

import hms.patient.AppointmentService;
import hms.patient.BillingService;
import hms.patient.FeedbackService;
import hms.patient.gui.AppointmentsForm;
import hms.patient.gui.BillingForm;
import hms.patient.gui.BookingForm;
import hms.patient.gui.FeedbackForm;
import hms.patient.gui.HistoryForm;
import hms.patient.gui.PatientDashboard;
import hms.patient.gui.ProfileForm;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Captures a PNG of every patient screen, for the report.
 *
 * Run this class on its own (in NetBeans: right-click the file, Run File).
 * It opens each window in turn, waits for it to paint, photographs it with
 * java.awt.Robot and writes the image to the screenshots folder. Nothing is
 * saved to the data files, so running it does not change any records.
 *
 * This is a development helper, not part of the system itself - it can be
 * deleted before the source code is submitted.
 *
 * @author Yousef
 */
public class ScreenshotTool {

    /** Where the images are written, relative to the project folder. */
    private static final String OUTPUT_DIR = "screenshots";

    /** Milliseconds to let a window finish painting before photographing it. */
    private static final int SETTLE_MS = 700;

    /** Invisible window border Windows includes in getBounds(). */
    private static final int BORDER_TRIM = 8;

    public static void main(String[] args) throws Exception {
        Theme.install();

        File dir = new File(OUTPUT_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            System.err.println("Could not create " + dir.getAbsolutePath());
            return;
        }

        LoginService loginService = new LoginService();
        Patient patient = (Patient) loginService.login("Yousef", "A123456");
        if (patient == null) {
            System.err.println("Could not sign in - check the username and password in this file.");
            return;
        }

        // Services are shared, exactly as PatientDashboard shares them.
        AppointmentService appointments = new AppointmentService();
        BillingService billing = new BillingService();
        FeedbackService feedback = new FeedbackService();

        // Screens to capture, in the order they appear in the report.
        Map<String, JFrame> screens = new LinkedHashMap<>();
        screens.put("01_login", new LoginGUI());
        screens.put("02_dashboard", new PatientDashboard(patient, loginService));
        screens.put("03_booking", new BookingForm(patient, appointments, billing));
        screens.put("04_appointments", new AppointmentsForm(patient, appointments));
        screens.put("05_medical_history", new HistoryForm(patient, appointments));
        screens.put("06_billing", new BillingForm(patient, appointments, billing));
        screens.put("07_feedback", new FeedbackForm(patient, appointments, feedback));
        screens.put("08_edit_profile", new ProfileForm(patient, loginService));

        Robot robot = new Robot();
        int saved = 0;
        for (Map.Entry<String, JFrame> entry : screens.entrySet()) {
            if (capture(robot, entry.getKey(), entry.getValue(), dir)) {
                saved++;
            }
        }

        System.out.println();
        System.out.println(saved + " screenshots written to " + dir.getAbsolutePath());
        System.exit(0);
    }

    /** Shows one window, photographs it, then closes it. */
    private static boolean capture(Robot robot, String name, JFrame frame, File dir) {
        try {
            SwingUtilities.invokeAndWait(() -> {
                frame.setAlwaysOnTop(true);      // keep other windows out of the shot
                frame.setLocation(80, 60);
                frame.setVisible(true);
                frame.toFront();
                frame.requestFocus();
            });
            Thread.sleep(SETTLE_MS);             // let Swing finish painting

            // Windows reports a few pixels of invisible resize border around
            // a window, which would capture whatever sits behind it.
            Rectangle bounds = frame.getBounds();
            bounds.x += BORDER_TRIM;
            bounds.width -= BORDER_TRIM * 2;
            bounds.height -= BORDER_TRIM;
            BufferedImage shot = robot.createScreenCapture(bounds);

            File out = new File(dir, name + ".png");
            ImageIO.write(shot, "png", out);
            System.out.printf("  %-22s %4d x %-4d  %s%n",
                    name, bounds.width, bounds.height, out.getName());

            SwingUtilities.invokeAndWait(frame::dispose);
            return true;
        } catch (IOException | InterruptedException
                | java.lang.reflect.InvocationTargetException e) {
            System.err.println("  " + name + " failed: " + e.getMessage());
            return false;
        }
    }
}
