/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.admin;

/**
 *
 * @author litya
 */
public class AssetRequest {
    private String requestId;
    private String appointmentId;
    private String testType;
    private String date;
    private String status;

    public AssetRequest(String requestId, String appointmentId, String testType, String date, String status) {
        this.requestId = requestId;
        this.appointmentId = appointmentId;
        this.testType = testType;
        this.date = date;
        this.status = status;
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getAppointmentId() { return appointmentId; }
    public void setAppointmentId(String appointmentId) { this.appointmentId = appointmentId; }

    public String getTestType() { return testType; }
    public void setTestType(String testType) { this.testType = testType; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String toCsvLine() {
        return requestId + "," + appointmentId + "," + testType + "," + date + "," + status;
    }

    public static AssetRequest fromCsvLine(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length >= 5) {
            return new AssetRequest(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim()
            );
        }
        return null;
    }
}
