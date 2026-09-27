/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.admin;

/**
 *
 * @author litya
 */
public class LabRequest {
    private String requestId;
    private String patientId;
    private String doctorId;
    private String testType;
    private String date;
    private String status;

    public LabRequest(String requestId, String patientId, String doctorId, String testType, String date, String status) {
        this.requestId = requestId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.testType = testType;
        this.date = date;
        this.status = status;
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public String getTestType() { return testType; }
    public void setTestType(String testType) { this.testType = testType; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String toCsvLine() {
        return requestId + "," + patientId + "," + doctorId + "," + testType + "," + date + "," + status;
    }

    public static LabRequest fromCsvLine(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length >= 6) {
            return new LabRequest(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim(),
                parts[5].trim()
            );
        }
        return null;
    }
}
