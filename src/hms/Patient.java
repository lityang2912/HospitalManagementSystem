/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms;

/**
 * A patient is a user whose role is fixed to PATIENT. Inherits all
 * identity fields and profile editing from user; the role string matches
 * the value stored in users.txt so login/role checks compare correctly.
 *
 * @author litya
 */
public class Patient extends user {

    public static final String ROLE = "PATIENT";

    public Patient(String userId, String username, String password, String name) {
        super(userId, username, password, name, ROLE);
    }
}
