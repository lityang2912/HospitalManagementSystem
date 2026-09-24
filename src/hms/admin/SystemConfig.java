package hms.admin;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author litya
 */
public class SystemConfig {
    private double baseConsultationRate;
    private double emergencySurcharge;
    private double serviceTax;
    private String insuranceNetwork;

    public SystemConfig(double baseConsultationRate, double emergencySurcharge, double serviceTax, String insuranceNetwork) {
        this.baseConsultationRate = baseConsultationRate;
        this.emergencySurcharge = emergencySurcharge;
        this.serviceTax = serviceTax;
        this.insuranceNetwork = insuranceNetwork;
    }

    public double getBaseConsultationRate() { return baseConsultationRate; }
    public void setBaseConsultationRate(double baseConsultationRate) { this.baseConsultationRate = baseConsultationRate; }

    public double getEmergencySurcharge() { return emergencySurcharge; }
    public void setEmergencySurcharge(double emergencySurcharge) { this.emergencySurcharge = emergencySurcharge; }

    public double getServiceTax() { return serviceTax; }
    public void setServiceTax(double serviceTax) { this.serviceTax = serviceTax; }

    public String getInsuranceNetwork() { return insuranceNetwork; }
    public void setInsuranceNetwork(String insuranceNetwork) { this.insuranceNetwork = insuranceNetwork; }

    public String toCsvLine() {
        return baseConsultationRate + "," + emergencySurcharge + "," + serviceTax + "," + insuranceNetwork;
    }

    public static SystemConfig fromCsvLine(String line) {
        String[] parts = line.split(",");
        if (parts.length >= 4) {
            try {
                return new SystemConfig(
                    Double.parseDouble(parts[0].trim()),
                    Double.parseDouble(parts[1].trim()),
                    Double.parseDouble(parts[2].trim()),
                    parts[3].trim()
                );
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
