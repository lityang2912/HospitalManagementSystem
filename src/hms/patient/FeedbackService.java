package hms.patient;

import java.util.ArrayList;
import java.util.List;

/**
 * Lets a patient rate and comment on a consultation that has taken place.
 *
 * Rules enforced here (they need the Appointment, not just the Feedback):
 *  - the appointment must be COMPLETED, or BOOKED and already in the past
 *  - a cancelled appointment cannot be rated
 *  - one feedback per appointment
 *
 * Rating range and comment sanitising are enforced by Feedback itself.
 *
 * @author Yousef
 */
public class FeedbackService {

    private static final String ID_PREFIX = "F";

    private final FeedbackFileHandler fileHandler;
    private final List<Feedback> feedbackList;

    public FeedbackService() {
        this(new FeedbackFileHandler());
    }

    public FeedbackService(FeedbackFileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.feedbackList = fileHandler.loadAll();
    }

    /** True if the patient is allowed to rate this appointment right now. */
    public boolean canGiveFeedback(Appointment appointment) {
        if (appointment.getStatus().equals(Appointment.CANCELLED)) {
            return false;
        }
        if (findByAppointment(appointment.getAppointmentId()) != null) {
            return false;
        }
        return appointment.getStatus().equals(Appointment.COMPLETED) || appointment.hasOccurred();
    }

    public Feedback submit(Appointment appointment, int rating, String comment) {
        if (appointment.getStatus().equals(Appointment.CANCELLED)) {
            throw new IllegalArgumentException("A cancelled appointment cannot be rated.");
        }
        if (findByAppointment(appointment.getAppointmentId()) != null) {
            throw new IllegalArgumentException("Feedback has already been given for this appointment.");
        }
        if (!appointment.getStatus().equals(Appointment.COMPLETED) && !appointment.hasOccurred()) {
            throw new IllegalArgumentException("You can rate a consultation only after it has taken place.");
        }
        Feedback feedback = new Feedback(generateNextId(), appointment.getAppointmentId(), rating, comment);
        feedbackList.add(feedback);
        fileHandler.saveAll(feedbackList);
        return feedback;
    }

    public Feedback findByAppointment(String appointmentId) {
        for (Feedback f : feedbackList) {
            if (f.getAppointmentId().equals(appointmentId)) {
                return f;
            }
        }
        return null;
    }

    /** Feedback a patient has given, matched through their appointments. */
    public List<Feedback> getFeedbackForAppointments(List<Appointment> patientAppointments) {
        List<Feedback> result = new ArrayList<>();
        for (Appointment a : patientAppointments) {
            Feedback f = findByAppointment(a.getAppointmentId());
            if (f != null) {
                result.add(f);
            }
        }
        return result;
    }

    /** Every feedback on record — for doctor ratings / reports. */
    public List<Feedback> getAllFeedback() {
        return new ArrayList<>(feedbackList);
    }

    private String generateNextId() {
        int max = 0;
        for (Feedback f : feedbackList) {
            max = Math.max(max, Integer.parseInt(f.getFeedbackId().substring(ID_PREFIX.length())));
        }
        return String.format("%s%03d", ID_PREFIX, max + 1);
    }
}
