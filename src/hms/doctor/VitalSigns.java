/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author User
 */
package hms.doctor;

public class VitalSigns {

    private String vitalId;
    private String patientId;
    private String doctorId;
    private String bloodPressure;
    private String heartRate;
    private String temperature;
    private String date;

    public VitalSigns(String vitalId, String patientId, String doctorId,
                      String bloodPressure, String heartRate,
                      String temperature, String date) {

        this.vitalId = vitalId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.bloodPressure = bloodPressure;
        this.heartRate = heartRate;
        this.temperature = temperature;
        this.date = date;
    }

    public String getVitalId() {
        return vitalId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getBloodPressure() {
        return bloodPressure;
    }

    public String getHeartRate() {
        return heartRate;
    }

    public String getTemperature() {
        return temperature;
    }

    public String getDate() {
        return date;
    }

    public String toFileLine() {
        return vitalId + "," + patientId + "," + doctorId + ","
                + bloodPressure + "," + heartRate + ","
                + temperature + "," + date;
    }
}

