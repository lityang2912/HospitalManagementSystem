package hms;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Renders source files and data files to PNG images for the report, with
 * line numbers and NetBeans-style colouring for keywords, strings and
 * comments.
 *
 * Producing the images from the files themselves means the listings in the
 * report always match the code that was submitted, and the text stays sharp
 * instead of being resampled from a screen capture.
 *
 * This is a development helper and can be removed before the source is
 * submitted.
 *
 * @author Yousef
 */
public class CodeImageTool {

    private static final String OUTPUT_DIR = "screenshots";

    private static final Font FONT = new Font("Consolas", Font.PLAIN, 14);
    private static final int LINE_HEIGHT = 19;
    private static final int PAD = 14;
    private static final int GUTTER = 44;

    private static final Color BACKGROUND = new Color(255, 255, 255);
    private static final Color GUTTER_BG = new Color(243, 243, 243);
    private static final Color LINE_NUMBER = new Color(150, 150, 150);
    private static final Color PLAIN = new Color(20, 20, 20);
    private static final Color KEYWORD = new Color(0, 0, 200);
    private static final Color STRING = new Color(200, 30, 30);
    private static final Color COMMENT = new Color(120, 130, 120);
    private static final Color BORDER = new Color(200, 200, 200);

    private static final List<String> KEYWORDS = List.of(
            "abstract", "boolean", "break", "case", "catch", "class", "continue",
            "default", "do", "double", "else", "extends", "final", "finally",
            "for", "if", "implements", "import", "int", "interface", "new",
            "package", "private", "protected", "public", "return", "static",
            "super", "switch", "this", "throw", "throws", "try", "void", "while");

    /** One image to produce: source file, line range and output name. */
    private record Job(String file, int from, int to, String out) {
    }

    public static void main(String[] args) throws IOException {
        File dir = new File(OUTPUT_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            System.err.println("Could not create " + dir.getAbsolutePath());
            return;
        }

        List<Job> jobs = new ArrayList<>();

        // --- code listings for the OOP concepts section ---
        jobs.add(new Job("src/hms/patient/Appointment.java", 18, 40, "code_1a_encapsulation_fields"));
        jobs.add(new Job("src/hms/patient/Appointment.java", 100, 150, "code_1b_encapsulation_methods"));
        jobs.add(new Job("src/hms/Patient.java", 1, 19, "code_2a_inheritance_patient"));
        jobs.add(new Job("src/hms/patient/AppointmentFileHandler.java", 1, 53, "code_2b_inheritance_handler"));
        jobs.add(new Job("src/hms/FileHandler.java", 25, 74, "code_3_abstraction_filehandler"));
        jobs.add(new Job("src/hms/LoginGUI.java", 56, 82, "code_4a_polymorphism_dispatch"));
        jobs.add(new Job("src/hms/patient/Appointment.java", 41, 66, "code_4b_polymorphism_constructors"));
        jobs.add(new Job("src/hms/Identifiable.java", 1, 17, "code_5a_interface"));
        jobs.add(new Job("src/hms/IdGenerator.java", 1, 35, "code_5b_interface_idgenerator"));

        // --- all ten data files, for the appendix ---
        for (String name : new String[]{"appointments", "assets", "assignment", "billing",
            "departments", "doctor_shifts", "feedback", "lab_requests", "system_config", "users"}) {
            jobs.add(new Job("data/" + name + ".txt", 1, 9999, "data_" + name));
        }

        int written = 0;
        for (Job job : jobs) {
            if (render(job, dir)) {
                written++;
            }
        }
        System.out.println();
        System.out.println(written + " images written to " + dir.getAbsolutePath());
    }

    private static boolean render(Job job, File dir) throws IOException {
        File source = new File(job.file());
        if (!source.exists()) {
            System.out.println("  skipped (missing): " + job.file());
            return false;
        }
        List<String> all = Files.readAllLines(source.toPath(), StandardCharsets.UTF_8);
        int from = Math.max(1, job.from());
        int to = Math.min(all.size(), job.to());
        List<String> lines = all.subList(from - 1, to);

        // measure
        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        Graphics2D pg = probe.createGraphics();
        pg.setFont(FONT);
        int widest = 0;
        for (String line : lines) {
            widest = Math.max(widest, measure(pg, line.replace("	", "    ")));
        }
        pg.dispose();

        int width = GUTTER + widest + PAD * 2;
        int height = lines.size() * LINE_HEIGHT + PAD * 2;

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setFont(FONT);

        g.setColor(BACKGROUND);
        g.fillRect(0, 0, width, height);
        g.setColor(GUTTER_BG);
        g.fillRect(0, 0, GUTTER - 6, height);
        g.setColor(BORDER);
        g.drawRect(0, 0, width - 1, height - 1);
        g.drawLine(GUTTER - 6, 0, GUTTER - 6, height);

        int y = PAD + LINE_HEIGHT - 5;
        int number = from;
        for (String raw : lines) {
            String line = raw.replace("\t", "    ");
            g.setColor(LINE_NUMBER);
            String num = String.valueOf(number++);
            g.drawString(num, GUTTER - 12 - g.getFontMetrics().stringWidth(num), y);
            drawColoured(g, line, GUTTER, y);
            y += LINE_HEIGHT;
        }
        g.dispose();

        File out = new File(dir, job.out() + ".png");
        ImageIO.write(img, "png", out);
        System.out.printf("  %-34s %4d x %-4d  lines %d-%d%n", out.getName(), width, height, from, to);
        return true;
    }

    /** Width of a line when drawn one character at a time, as drawColoured does. */
    private static int measure(Graphics2D g, String line) {
        int total = 0;
        for (int i = 0; i < line.length(); i++) {
            total += g.getFontMetrics().charWidth(line.charAt(i));
        }
        return total;
    }

    /** Draws one line, colouring comments, strings and keywords. */
    private static void drawColoured(Graphics2D g, String line, int x, int y) {
        String trimmed = line.trim();
        if (trimmed.startsWith("//") || trimmed.startsWith("*") || trimmed.startsWith("/*")) {
            g.setColor(COMMENT);
            g.drawString(line, x, y);
            return;
        }
        int cursor = x;
        int i = 0;
        while (i < line.length()) {
            char c = line.charAt(i);
            if (c == '"') {                                   // string literal
                int end = line.indexOf('"', i + 1);
                while (end > 0 && line.charAt(end - 1) == '\\') {
                    end = line.indexOf('"', end + 1);
                }
                if (end < 0) {
                    end = line.length() - 1;
                }
                String text = line.substring(i, Math.min(end + 1, line.length()));
                g.setColor(STRING);
                g.drawString(text, cursor, y);
                cursor += g.getFontMetrics().stringWidth(text);
                i = end + 1;
            } else if (Character.isLetter(c)) {               // word
                int end = i;
                while (end < line.length() && (Character.isLetterOrDigit(line.charAt(end)) || line.charAt(end) == '_')) {
                    end++;
                }
                String word = line.substring(i, end);
                g.setColor(KEYWORDS.contains(word) ? KEYWORD : PLAIN);
                g.drawString(word, cursor, y);
                cursor += g.getFontMetrics().stringWidth(word);
                i = end;
            } else {                                          // punctuation or space
                String text = String.valueOf(c);
                g.setColor(PLAIN);
                g.drawString(text, cursor, y);
                cursor += g.getFontMetrics().stringWidth(text);
                i++;
            }
        }
    }
}
