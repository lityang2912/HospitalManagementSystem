package hms.patient;

import hms.FileHandler;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Persists Appointment objects to appointments.txt.
 *
 * Line format (one appointment per line):
 *   appointmentId,patientId,doctorId,date,time,status
 *   e.g. A002,P001,D001,2026-09-20,09:30,BOOKED
 *
 * LocalDate and LocalTime use their ISO toString()/parse() pair, which are
 * exact inverses, so no custom date formatter is needed. All the file
 * reading/writing is inherited from FileHandler; this class only knows how
 * one Appointment maps to one line.
 *
 * @author Yousef
 */
public class AppointmentFileHandler extends FileHandler<Appointment> {

    public static final String FILE_PATH = "data/appointments.txt";

    public AppointmentFileHandler() {
        super(FILE_PATH);
    }

    @Override
    protected String toLine(Appointment a) {
        return String.join(SEPARATOR,
                a.getAppointmentId(),
                a.getPatientId(),
                a.getDoctorId(),
                a.getDate().toString(),
                a.getTime().toString(),
                a.getStatus());
    }

    @Override
    protected Appointment fromLine(String line) {
        String[] f = line.split(SEPARATOR);
        // Uses the 6-argument "rebuild" constructor so the saved status is kept.
        return new Appointment(
                f[0],
                f[1],
                f[2],
                LocalDate.parse(f[3]),
                LocalTime.parse(f[4]),
                f[5]);
    }
}
