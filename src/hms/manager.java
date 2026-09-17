/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms;

/**
 *
 * @author litya
 */
public class manager extends user {

    public manager(String userId, String username, String password, String name) {
        super(userId, username, password, name, UserFileHandler.ROLE_MANAGER);
    }
}
