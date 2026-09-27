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
public class LabRequestFileHandler extends FileHandler<LabRequest> {

    public LabRequestFileHandler() {
        super("data/lab_requests.txt");
    }

    @Override
    protected String toLine(LabRequest obj) {
        return obj.toCsvLine();
    }

    @Override
    protected LabRequest fromLine(String line) {
        return LabRequest.fromCsvLine(line);
    }
}
