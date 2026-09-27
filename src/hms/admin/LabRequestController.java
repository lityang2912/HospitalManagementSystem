package hms.admin;

import java.util.List;

/**
 *
 * @author litya
 */
public class LabRequestController {

    private final LabRequestFileHandler fileHandler = new LabRequestFileHandler();

    public List<LabRequest> loadAllRequests() {
        return fileHandler.loadAll();
    }

    public boolean saveOrUpdateRequest(String requestId, String patientId, String doctorId, String testType, String date, Object statusItem) throws IllegalArgumentException {
        if (requestId == null || requestId.trim().isEmpty()) {
            throw new IllegalArgumentException("Request ID is required.");
        }
        if (statusItem == null) {
            throw new IllegalArgumentException("Please select a status.");
        }

        String reqIdStr = requestId.trim();
        String patIdStr = (patientId != null) ? patientId.trim() : "";
        String docIdStr = (doctorId != null) ? doctorId.trim() : "";
        String testTypeStr = (testType != null) ? testType.trim() : "";
        String dateStr = (date != null) ? date.trim() : "";
        String statusStr = statusItem.toString().trim();

        List<LabRequest> list = loadAllRequests();
        boolean exists = false;

        for (LabRequest req : list) {
            if (req.getRequestId().equalsIgnoreCase(reqIdStr)) {
                req.setPatientId(patIdStr);
                req.setDoctorId(docIdStr);
                req.setTestType(testTypeStr);
                req.setDate(dateStr);
                req.setStatus(statusStr);
                exists = true;
                break;
            }
        }

        if (!exists) {
            list.add(new LabRequest(reqIdStr, patIdStr, docIdStr, testTypeStr, dateStr, statusStr));
        }

        fileHandler.saveAll(list);
        return true;
    }
}