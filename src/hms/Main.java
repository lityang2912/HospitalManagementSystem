/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package hms;

/**
 * Entry point of the Hospital Management System.
 *
 * Every role starts at the same login screen; LoginGUI checks the
 * credentials and opens the dashboard that matches the user's role.
 *
 * @author litya
 */
public class Main {

    public static void main(String[] args) {
        Theme.install();          // one look and feel for every module
        javax.swing.SwingUtilities.invokeLater(() -> new LoginGUI().setVisible(true));
    }
}
