/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.admin;

import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author litya
 */
public class SystemConfigController {

    private final SystemConfigFileHandler fileHandler = new SystemConfigFileHandler();

    /**
     * Loads the current configuration from file. Returns default settings if no file exists.
     */
    public SystemConfig loadConfig() {
        List<SystemConfig> list = fileHandler.loadAll();
        if (!list.isEmpty() && list.get(0) != null) {
            return list.get(0);
        }
        // Default values matching your UI layout
        return new SystemConfig(50.00, 30.00, 6.00, "AIA, Prudential, Great Eastern, Allianz");
    }

    /**
     * Validates and updates the configuration settings in data/system_config.txt.
     */
    public boolean saveConfig(String baseRateStr, String surchargeStr, String taxStr, String insuranceStr) throws IllegalArgumentException {
        if (baseRateStr == null || baseRateStr.trim().isEmpty() ||
            surchargeStr == null || surchargeStr.trim().isEmpty() ||
            taxStr == null || taxStr.trim().isEmpty() ||
            insuranceStr == null || insuranceStr.trim().isEmpty()) {
            throw new IllegalArgumentException("All configuration fields are required.");
        }

        double baseRate;
        double surcharge;
        double tax;

        try {
            baseRate = Double.parseDouble(baseRateStr.trim());
            surcharge = Double.parseDouble(surchargeStr.trim());
            tax = Double.parseDouble(taxStr.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Base Rate, Surcharge, and Service Tax must be valid numbers.");
        }

        if (baseRate < 0 || surcharge < 0 || tax < 0) {
            throw new IllegalArgumentException("Rates and tax values cannot be negative.");
        }

        SystemConfig newConfig = new SystemConfig(baseRate, surcharge, tax, insuranceStr.trim());
        
        List<SystemConfig> list = new ArrayList<>();
        list.add(newConfig);
        fileHandler.saveAll(list);
        return true;
    }
}
