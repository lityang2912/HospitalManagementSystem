package hms.patient;

import hms.FileHandler;

import java.time.LocalDate;

/**
 * Persists Billing objects to billing.txt.
 *
 * Line format (one bill per line):
 *   billingId,appointmentId,amount,paymentDate
 *   e.g. B001,A002,50.0,2026-09-17
 *
 * @author Yousef
 */
public class BillingFileHandler extends FileHandler<Billing> {

    public static final String FILE_PATH = "data/billing.txt";

    public BillingFileHandler() {
        super(FILE_PATH);
    }

    @Override
    protected String toLine(Billing b) {
        return String.join(SEPARATOR,
                b.getBillingId(),
                b.getAppointmentId(),
                String.valueOf(b.getAmount()),
                b.getPaymentDate().toString());
    }

    @Override
    protected Billing fromLine(String line) {
        String[] f = line.split(SEPARATOR);
        // 4-argument "rebuild" constructor keeps the saved payment date.
        return new Billing(
                f[0],
                f[1],
                Double.parseDouble(f[2]),
                LocalDate.parse(f[3]));
    }
}
