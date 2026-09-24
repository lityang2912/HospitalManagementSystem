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
public class SystemConfigFileHandler extends FileHandler<SystemConfig> {

    public SystemConfigFileHandler() {
        super("data/system_config.txt");
    }

    @Override
    protected String toLine(SystemConfig obj) {
        return obj.toCsvLine();
    }

    @Override
    protected SystemConfig fromLine(String line) {
        return SystemConfig.fromCsvLine(line);
    }
}
