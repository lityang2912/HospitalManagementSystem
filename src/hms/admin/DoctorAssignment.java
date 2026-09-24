package hms.admin;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author litya
 */
public class DoctorAssignment {
    private String doctorId;
    private String doctorName;
    private String managerId;
    private String managerName;

    public DoctorAssignment(String doctorId, String doctorName, String managerId, String managerName) {
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.managerId = managerId;
        this.managerName = managerName;
    }

    public String getDoctorId() { return doctorId; }
    public String getDoctorName() { return doctorName; }
    public String getManagerId() { return managerId; }
    public String getManagerName() { return managerName; }

    public String toCsvLine() {
        return doctorId + "," + doctorName + "," + managerId + "," + managerName;
    }

    public static DoctorAssignment fromCsvLine(String line) {
        String[] parts = line.split(",");
        if (parts.length >= 4) {
            return new DoctorAssignment(parts[0].trim(), parts[1].trim(), parts[2].trim(), parts[3].trim());
        }
        return null;
    }
}