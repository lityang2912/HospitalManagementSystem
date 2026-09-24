/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author User
 */
package hms.doctor;

public class LabRequest {

    private String requestId;
    private String patientId;
    private String doctorId;
    private String testType;
    private String date;
    private String status;

    public LabRequest(String requestId, String patientId, String doctorId,
                      String testType, String date, String status) {

        this.requestId = requestId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.testType = testType;
        this.date = date;
        this.status = status;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getTestType() {
        return testType;
    }

    public String getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    public String toFileLine() {
        return requestId + "," + patientId + "," + doctorId + ","
                + testType + "," + date + "," + status;
    }
}


