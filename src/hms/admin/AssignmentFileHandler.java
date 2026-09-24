/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.admin;

import hms.FileHandler;

/**
 *
 * @author litya
 */
public class AssignmentFileHandler extends FileHandler<DoctorAssignment> {

    public AssignmentFileHandler() {
        super("data/assignment.txt");
    }

    @Override
    protected String toLine(DoctorAssignment obj) {
        return obj.toCsvLine();
    }

    @Override
    protected DoctorAssignment fromLine(String line) {
        return DoctorAssignment.fromCsvLine(line);
    }
}