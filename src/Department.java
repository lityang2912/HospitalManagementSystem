/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author hi6to
 */
package hms;

public class Department {
    private String deptName;
    private String description;

    public Department(String deptName, String description) {
        this.deptName = deptName;
        this.description = description;
    }

    public String getDeptName() {
        return deptName;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return deptName + "," + description;
    }
}