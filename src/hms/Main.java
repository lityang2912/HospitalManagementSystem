/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package hms;

import hms.manager.ManagerGUI;

/**
 *
 * @author litya
 */
public class Main {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
         Manager currentManager = new Manager(
                "M001",
                "manager01",
                "1234",
                "Medical Manager"
        );

        ManagerGUI managerGUI = new ManagerGUI(currentManager);
        managerGUI.setVisible(true);
    }
    

}
