package hms.patient;

import hms.Identifiable;
import java.time.LocalDate;

/**
 * Represents a paid bill for one appointment. Payment is required at
 * booking time in this design, so every Billing record that exists is,
 * by definition, already paid — there is no status field, and no field
 * is ever changed after creation. All fields are final: the compiler
 * enforces the "never changes" rule instead of a comment promising it.
 *
 * @author Yousef
 */
public class Billing implements Identifiable {

    private final String billingId;
    private final String appointmentId;
    private final double amount;
    private final LocalDate paymentDate;

    /**
     * Constructor for a NEW bill (used by BillingService at booking time).
     * The payment date is a fact about creation, so it is always today —
     * the caller does not get to choose it.
     */
    public Billing(String billingId, String appointmentId, double amount) {
        this(billingId, appointmentId, amount, LocalDate.now());
    }

    /**
     * Constructor for REBUILDING a bill from a saved line in billing.txt
     * (used by BillingFileHandler), where the payment date is whatever
     * was recorded.
     */
    public Billing(String billingId, String appointmentId, double amount, LocalDate paymentDate) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive, got " + amount);
        }
        this.billingId = billingId;
        this.appointmentId = appointmentId;
        this.amount = amount;
        this.paymentDate = paymentDate;
    }

    public String getBillingId() {
        return billingId;
    }

    @Override
    public String getId() {
        return billingId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    /** Human-readable form for the GUI. The CSV line for billing.txt is the file handler's job. */
    @Override
    public String toString() {
        return billingId + " | Appointment: " + appointmentId
                + " | Amount: RM " + String.format("%.2f", amount)
                + " | Paid on: " + paymentDate;
    }
}
