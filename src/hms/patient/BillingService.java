package hms.patient;

import hms.IdGenerator;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates and looks up bills. Payment happens at booking time, so a bill
 * is created immediately after an appointment is booked and every bill
 * that exists is paid.
 *
 * ASSUMPTION: a flat consultation rate for every doctor. When Member 1's
 * admin module provides configurable base rates / insurance networks,
 * replace CONSULTATION_RATE with that lookup.
 *
 * @author Yousef
 */
public class BillingService {

    public static final double CONSULTATION_RATE = 50.00;

    private static final String ID_PREFIX = "B";

    private final BillingFileHandler fileHandler;
    private final List<Billing> bills;

    public BillingService() {
        this(new BillingFileHandler());
    }

    public BillingService(BillingFileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.bills = fileHandler.loadAll();
    }

    /**
     * Re-reads the file. Call this before showing data that another part of
     * the system (e.g. the doctor module) may have changed since start-up.
     */
    public void reload() {
        bills.clear();
        bills.addAll(fileHandler.loadAll());
    }

    /** Charges the flat rate for a newly booked appointment and saves the bill. */
    public Billing payForAppointment(Appointment appointment) {
        if (findByAppointment(appointment.getAppointmentId()) != null) {
            throw new IllegalArgumentException(
                    "Appointment " + appointment.getAppointmentId() + " has already been paid.");
        }
        Billing bill = new Billing(IdGenerator.next(ID_PREFIX, bills), appointment.getAppointmentId(), CONSULTATION_RATE);
        bills.add(bill);
        fileHandler.saveAll(bills);
        return bill;
    }

    public Billing findByAppointment(String appointmentId) {
        for (Billing b : bills) {
            if (b.getAppointmentId().equals(appointmentId)) {
                return b;
            }
        }
        return null;
    }

    /**
     * Bills belonging to a patient. Billing only stores appointmentId, so
     * the caller passes the patient's appointments (from AppointmentService)
     * and this method matches bills against them.
     */
    public List<Billing> getBillsForAppointments(List<Appointment> patientAppointments) {
        List<Billing> result = new ArrayList<>();
        for (Appointment a : patientAppointments) {
            Billing b = findByAppointment(a.getAppointmentId());
            if (b != null) {
                result.add(b);
            }
        }
        return result;
    }

    /** Every bill on record — for Member 2's revenue reports. */
    public List<Billing> getAllBills() {
        return new ArrayList<>(bills);
    }

}
