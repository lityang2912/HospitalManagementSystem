package hms.patient;

import hms.FileHandler;

import java.time.LocalDate;

/**
 * Persists Feedback objects to feedback.txt.
 *
 * Line format (one feedback per line):
 *   feedbackId,appointmentId,rating,comment,feedbackDate
 *   e.g. F001,A002,4,Great doctor; very patient,2026-09-17
 *
 * The comment never contains a comma or newline because Feedback's
 * constructor sanitises it, so a plain split() is safe here.
 *
 * @author Yousef
 */
public class FeedbackFileHandler extends FileHandler<Feedback> {

    public static final String FILE_PATH = "data/feedback.txt";

    public FeedbackFileHandler() {
        super(FILE_PATH);
    }

    @Override
    protected String toLine(Feedback f) {
        return String.join(SEPARATOR,
                f.getFeedbackId(),
                f.getAppointmentId(),
                String.valueOf(f.getRating()),
                f.getComment(),
                f.getFeedbackDate().toString());
    }

    @Override
    protected Feedback fromLine(String line) {
        // -1 keeps trailing empty fields, so an empty comment still yields 5 parts.
        String[] f = line.split(SEPARATOR, -1);
        // 5-argument "rebuild" constructor keeps the saved feedback date.
        return new Feedback(
                f[0],
                f[1],
                Integer.parseInt(f[2]),
                f[3],
                LocalDate.parse(f[4]));
    }
}
