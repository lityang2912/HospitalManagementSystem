package hms.patient;

import hms.Identifiable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents one consultation booking between a patient and a doctor.
 * Data class only: it knows about its own state and the rules that depend
 * on that state (24-hour rule, valid status transitions). Booking logic
 * that needs other appointments (availability checks, ID generation) lives
 * in AppointmentService.
 *
 * @author Yousef
 */
public class Appointment implements Identifiable {

    // Status constants: static because they belong to the class, not to any
    // one appointment; final so nobody can reassign them; public so the
    // service, file handler and GUI all compare against the same strings.
    public static final String BOOKED = "BOOKED";
    public static final String CANCELLED = "CANCELLED";
    public static final String COMPLETED = "COMPLETED";

    // Minimum notice (in hours) required to reschedule or cancel.
    public static final int MODIFY_NOTICE_HOURS = 24;

    // Identity fields: set once in the constructor, never changed -> no setters.
    private String appointmentId;
    private String patientId;
    private String doctorId;

    // Mutable state: changed only through reschedule() / cancel() / markCompleted(),
    // never through plain setters, so the object always stays valid.
    private LocalDate date;
    private LocalTime time;
    private String status;

    /**
     * Constructor for a NEW booking (used by the GUI / AppointmentService).
     * A new appointment is always BOOKED, so the caller does not get to
     * choose the status.
     */
    public Appointment(String appointmentId, String patientId, String doctorId,
                       LocalDate date, LocalTime time) {
        this(appointmentId, patientId, doctorId, date, time, BOOKED);
    }

    /**
     * Constructor for REBUILDING an appointment from a saved line in
     * appointments.txt (used by AppointmentFileHandler). This is the only
     * place an arbitrary status is accepted, because the file handler only
     * ever passes back strings our own code wrote.
     */
    public Appointment(String appointmentId, String patientId, String doctorId,
                       LocalDate date, LocalTime time, String status) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.time = time;
        this.status = status;
    }

    // ---------- Getters ----------

    public String getAppointmentId() {
        return appointmentId;
    }

    @Override
    public String getId() {
        return appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
    }

    public String getStatus() {
        return status;
    }

    // ---------- Behaviour ----------

    /**
     * 24-hour rule: an appointment can only be rescheduled or cancelled if it
     * is still BOOKED and starts more than MODIFY_NOTICE_HOURS from now.
     * This is a property of the appointment's own data, so it lives here;
     * AppointmentService is what enforces it before allowing the action.
     */
    public boolean canBeModified() {
        if (!status.equals(BOOKED)) {
            return false;
        }
        LocalDateTime start = LocalDateTime.of(date, time);
        LocalDateTime cutoff = LocalDateTime.now().plusHours(MODIFY_NOTICE_HOURS);
        return start.isAfter(cutoff);
    }

    /**
     * True once the appointment's date/time has passed. Lets FeedbackService
     * accept feedback for a past appointment even if a doctor has not yet
     * marked it COMPLETED.
     */
    public boolean hasOccurred() {
        return LocalDateTime.of(date, time).isBefore(LocalDateTime.now());
    }

    /**
     * Moves the appointment to a new date and time in one step, so the object
     * is never left half-updated (new date, old time). Status stays BOOKED.
     * Returns false and changes nothing if the 24-hour rule blocks it.
     */
    public boolean reschedule(LocalDate newDate, LocalTime newTime) {
        if (!canBeModified()) {
            return false;
        }
        this.date = newDate;
        this.time = newTime;
        return true;
    }

    /**
     * Marks the appointment CANCELLED. The record is kept (never deleted)
     * so Billing / Feedback references and reports still work.
     * Returns false and changes nothing if the 24-hour rule blocks it.
     */
    public boolean cancel() {
        if (!canBeModified()) {
            return false;
        }
        this.status = CANCELLED;
        return true;
    }

    /**
     * Marks the appointment COMPLETED. Only a BOOKED appointment can be
     * completed; a cancelled one never happened.
     */
    public boolean markCompleted() {
        if (!status.equals(BOOKED)) {
            return false;
        }
        this.status = COMPLETED;
        return true;
    }

    /** Human-readable form for the GUI. The CSV line for appointments.txt is the file handler's job. */
    @Override
    public String toString() {
        return appointmentId + " | Patient: " + patientId + " | Doctor: " + doctorId
                + " | " + date + " " + time.format(DateTimeFormatter.ofPattern("HH:mm"))
                + " | " + status;
    }
}
