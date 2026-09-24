/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hms.admin;

import java.util.List;
/**
 *
 * @author litya
 */
public class AssetController {

    private final AssetFileHandler fileHandler = new AssetFileHandler();

    public List<AssetRequest> loadAllRequests() {
        return fileHandler.loadAll();
    }

    public boolean saveOrUpdateRequest(String reqId, String apptId, String testType, String date, Object statusItem) throws IllegalArgumentException {
        if (reqId == null || reqId.trim().isEmpty()) {
            throw new IllegalArgumentException("Request ID is required.");
        }
        if (statusItem == null) {
            throw new IllegalArgumentException("Please select a status.");
        }

        String status = statusItem.toString().trim();
        List<AssetRequest> list = loadAllRequests();
        boolean exists = false;

        for (AssetRequest ar : list) {
            if (ar.getRequestId().equalsIgnoreCase(reqId.trim())) {
                ar.setAppointmentId(apptId.trim());
                ar.setTestType(testType.trim());
                ar.setDate(date.trim());
                ar.setStatus(status);
                exists = true;
                break;
            }
        }

        if (!exists) {
            list.add(new AssetRequest(reqId.trim(), apptId.trim(), testType.trim(), date.trim(), status));
        }

        fileHandler.saveAll(list);
        return true;
    }
}
