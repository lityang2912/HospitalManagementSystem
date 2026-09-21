package hms.patient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import hms.IdGenerator;
import java.util.ArrayList;
import java.util.List;

/**
 * Business logic for booking, browsing, rescheduling and cancelling
 * appointments. This is the only class that decides WHETHER an action is
 * allowed by looking at OTHER appointments (slot clashes, ID generation);
 * rules that depend on one appointment alone live in Appointment itself.
 *
 * Persistence: the list is loaded once from the file handler and saved
 * after every change, so callers never touch the file directly.
 *
 * Business-rule failures are reported as IllegalArgumentException with a
 * user-readable message; the GUI catches it and shows the message.
 *
 * @author Yousef
 */
public class AppointmentService {

    /**
     * Consultation slots offered every day. ASSUMPTION: a fixed 09:00-17:00
     * hourly schedule for every doctor. When Member 2's doctor roster is
     * available, replace this with a lookup of the doctor's actual shift.
     */
    private static final LocalTime FIRST_SLOT = LocalTime.of(9, 0);
    private static final LocalTime LAST_SLOT = LocalTime.of(17, 0);
    private static final int SLOT_MINUTES = 60;

    private static final String ID_PREFIX = "A";

    private final AppointmentFileHandler fileHandler;
    private final List<Appointment> appointments;

    public AppointmentService() {
        this(new AppointmentFileHandler());
    }

    /** Lets a test (or a future change) supply a different handler. */
    public AppointmentService(AppointmentFileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.appointments = fileHandler.loadAll();
    }

    /**
     * Re-reads the file. Call this before showing data that another part of
     * the system (e.g. the doctor module) may have changed since start-up.
     */
    public void reload() {
        appointments.clear();
        appointments.addAll(fileHandler.loadAll());
    }

    // ---------- Browsing ----------

    /** Every slot of the day, whether taken or not. */
    public List<LocalTime> getAllSlots() {
        List<LocalTime> slots = new ArrayList<>();
        for (LocalTime t = FIRST_SLOT; !t.isAfter(LAST_SLOT); t = t.plusMinutes(SLOT_MINUTES)) {
            slots.add(t);
        }
        return slots;
    }

    /**
     * Slots a patient can still book with this doctor on this date:
     * the daily schedule minus BOOKED appointments, minus slots already
     * in the past.
     */
    public List<LocalTime> getAvailableSlots(String doctorId, LocalDate date) {
        List<LocalTime> available = new ArrayList<>();
        for (LocalTime slot : getAllSlots()) {
            boolean inPast = LocalDateTime.of(date, slot).isBefore(LocalDateTime.now());
            if (!inPast && isSlotFree(doctorId, date, slot)) {
                available.add(slot);
            }
        }
        return available;
    }

    public boolean isSlotFree(String doctorId, LocalDate date, LocalTime time) {
        for (Appointment a : appointments) {
            if (a.getDoctorId().equals(doctorId)
                    && a.getDate().equals(date)
                    && a.getTime().equals(time)
                    && a.getStatus().equals(Appointment.BOOKED)) {
                return false;
            }
        }
        return true;
    }

    public List<Appointment> getAppointmentsForPatient(String patientId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.getPatientId().equals(patientId)) {
                result.add(a);
            }
        }
        return result;
    }

    /** For the doctor module: this doctor's appointments (all statuses), e.g. today's consultation list. */
    public List<Appointment> getAppointmentsForDoctor(String doctorId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.getDoctorId().equals(doctorId)) {
                result.add(a);
            }
        }
        return result;
    }

    public Appointment findById(String appointmentId) {
        for (Appointment a : appointments) {
            if (a.getAppointmentId().equals(appointmentId)) {
                return a;
            }
        }
        return null;
    }

    // ---------- Actions ----------

    /**
     * Books a new appointment and saves it. Throws IllegalArgumentException
     * with a readable message if the slot is invalid, in the past, or taken.
     */
    public Appointment book(String patientId, String doctorId, LocalDate date, LocalTime time) {
        if (!getAllSlots().contains(time)) {
            throw new IllegalArgumentException("Not a valid consultation slot: " + time);
        }
        if (LocalDateTime.of(date, time).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot book a slot in the past.");
        }
        if (!isSlotFree(doctorId, date, time)) {
            throw new IllegalArgumentException("That slot is already booked. Please choose another.");
        }
        Appointment appointment = new Appointment(IdGenerator.next(ID_PREFIX, appointments), patientId, doctorId, date, time);
        appointments.add(appointment);
        fileHandler.saveAll(appointments);
        return appointment;
    }

    /**
     * Moves an existing appointment. Checks the 24-hour rule first so the
     * patient gets a clear message instead of a silent failure.
     */
    public void reschedule(String appointmentId, LocalDate newDate, LocalTime newTime) {
        Appointment appointment = requireAppointment(appointmentId);
        if (!appointment.canBeModified()) {
            throw new IllegalArgumentException(
                    "Appointments can only be changed more than "
                    + Appointment.MODIFY_NOTICE_HOURS + " hours in advance.");
        }
        if (!getAllSlots().contains(newTime)) {
            throw new IllegalArgumentException("Not a valid consultation slot: " + newTime);
        }
        if (LocalDateTime.of(newDate, newTime).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot move an appointment into the past.");
        }
        if (!isSlotFree(appointment.getDoctorId(), newDate, newTime)) {
            throw new IllegalArgumentException("That slot is already booked. Please choose another.");
        }
        appointment.reschedule(newDate, newTime);
        fileHandler.saveAll(appointments);
    }

    /** Marks an appointment CANCELLED (the record is kept for billing/feedback/reports). */
    public void cancel(String appointmentId) {
        Appointment appointment = requireAppointment(appointmentId);
        if (!appointment.canBeModified()) {
            throw new IllegalArgumentException(
                    "Appointments can only be cancelled more than "
                    + Appointment.MODIFY_NOTICE_HOURS + " hours in advance.");
        }
        appointment.cancel();
        fileHandler.saveAll(appointments);
    }

    /** For the doctor side (Member 3) to call once a consultation is done. */
    public void markCompleted(String appointmentId) {
        Appointment appointment = requireAppointment(appointmentId);
        if (!appointment.markCompleted()) {
            throw new IllegalArgumentException("Only a BOOKED appointment can be completed.");
        }
        fileHandler.saveAll(appointments);
    }

    // ---------- Helpers ----------

    private Appointment requireAppointment(String appointmentId) {
        Appointment appointment = findById(appointmentId);
        if (appointment == null) {
            throw new IllegalArgumentException("No appointment with ID " + appointmentId);
        }
        return appointment;
    }

}
