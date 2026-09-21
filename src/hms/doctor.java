/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms;

public class doctor extends user {

    private String specialization;

    /** Matches the 5 columns of users.txt; specialization can be set later. */
    public doctor(String userId, String username, String password, String name) {
        this(userId, username, password, name, "");
    }

    public doctor(String userId, String username, String password, String name, String specialization) {
        super(userId, username, password, name, UserFileHandler.ROLE_DOCTOR);
        this.specialization = specialization;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
}