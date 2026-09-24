/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.manager;

/**
 *
 * @author hi6to
 */
public class DoctorShift {

    private String shiftId;
    private String doctorId;
    private String date;
    private String startTime;
    private String endTime;

    public DoctorShift(String shiftId, String doctorId, String date,
                       String startTime, String endTime) {

        this.shiftId = shiftId;
        this.doctorId = doctorId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getShiftId() {
        return shiftId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getDate() {
        return date;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String toFileLine() {

        return shiftId + ","
                + doctorId + ","
                + date + ","
                + startTime + ","
                + endTime;
    }
}