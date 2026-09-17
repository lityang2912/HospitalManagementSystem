package hms.patient;

import hms.Identifiable;
import java.time.LocalDate;

/**
 * Represents a patient's rating and comment for one completed appointment.
 * Like Billing, nothing changes after creation: all fields are final and
 * there are no setters. The constructor is the single gate every Feedback
 * passes through, so validation (rating range) and sanitising (comment
 * text) both live here — an invalid Feedback should never exist at all.
 *
 * @author Yousef
 */
public class Feedback implements Identifiable {

    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 5;

    private final String feedbackId;
    private final String appointmentId;
    private final int rating;
    private final String comment;
    private final LocalDate feedbackDate;

    /**
     * Constructor for NEW feedback (used by FeedbackService when a patient
     * submits). The date is always today; the caller does not choose it.
     */
    public Feedback(String feedbackId, String appointmentId, int rating, String comment) {
        this(feedbackId, appointmentId, rating, comment, LocalDate.now());
    }

    /**
     * Constructor for REBUILDING feedback from a saved line in feedback.txt
     * (used by FeedbackFileHandler).
     */
    public Feedback(String feedbackId, String appointmentId, int rating,
                    String comment, LocalDate feedbackDate) {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new IllegalArgumentException(
                    "Rating must be between " + MIN_RATING + " and " + MAX_RATING + ", got " + rating);
        }
        this.feedbackId = feedbackId;
        this.appointmentId = appointmentId;
        this.rating = rating;
        this.comment = sanitise(comment);
        this.feedbackDate = feedbackDate;
    }

    /**
     * Free text from a patient can contain commas and line breaks, which
     * would corrupt a comma-separated record in feedback.txt. Replacing
     * them here means every Feedback is safe to save, no matter who
     * created it.
     */
    private static String sanitise(String text) {
        if (text == null) {
            return "";
        }
        return text.replace(",", ";")
                   .replace("\r", " ")
                   .replace("\n", " ")
                   .trim();
    }

    public String getFeedbackId() {
        return feedbackId;
    }

    @Override
    public String getId() {
        return feedbackId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public LocalDate getFeedbackDate() {
        return feedbackDate;
    }

    /** Human-readable form for the GUI. The CSV line for feedback.txt is the file handler's job. */
    @Override
    public String toString() {
        return feedbackId + " | Appointment: " + appointmentId
                + " | Rating: " + rating + "/" + MAX_RATING
                + " | \"" + comment + "\" | " + feedbackDate;
    }
}
