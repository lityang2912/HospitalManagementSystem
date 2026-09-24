/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.doctor;

public class ConsultationNote {

    private String noteId;
    private String patientId;
    private String doctorId;
    private String date;
    private String notes;

    public ConsultationNote(String noteId, String patientId, String doctorId,
                            String date, String notes) {
        this.noteId = noteId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.notes = notes;
    }

    public String getNoteId() {
        return noteId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getDate() {
        return date;
    }

    public String getNotes() {
        return notes;
    }

    public String toFileLine() {
        return noteId + "," + patientId + "," + doctorId + "," + date + "," + notes;
    }
}

