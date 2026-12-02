package upark.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import upark.model.HistoryRecord;
import upark.model.ParkingArea;
import upark.model.ParkingLot;
import upark.model.ParkingSpot;
import upark.model.Report;
import upark.model.Vehicle;
import upark.model.VehicleFactory;
import upark.service.ReportService;

/**
 * DataStore
 * Saves the parking lot, the history and the reports in ONE JSON file
 * (data/upark-data.json) and loads them again when the server starts.
 * No database is needed. If the file does not exist, everything starts empty.
 */
public class DataStore {
    private final Path file;
    private ParkingLot lot = new ParkingLot();
    private ReportService reports = new ReportService();

    public DataStore(Path file) {
        this.file = file;
    }

    public ParkingLot getLot() {
        return lot;
    }

    public ReportService getReports() {
        return reports;
    }

    /* ------------------------------ load ------------------------------ */

    @SuppressWarnings("unchecked")
    public void load() {
        if (!Files.exists(file)) {
            System.out.println("No saved data yet. Starting with every area empty.");
            return;
        }
        try {
            Map<String, Object> root = Json.parseObject(Files.readString(file, StandardCharsets.UTF_8));

            List<ParkingArea> areas = new ArrayList<>();
            for (Object item : (List<Object>) root.get("areas")) {
                areas.add(areaFromMap((Map<String, Object>) item));
            }
            List<HistoryRecord> history = new ArrayList<>();
            for (Object item : (List<Object>) root.get("history")) {
                history.add(recordFromMap((Map<String, Object>) item));
            }
            List<Report> reportList = new ArrayList<>();
            for (Object item : (List<Object>) root.get("reports")) {
                reportList.add(reportFromMap((Map<String, Object>) item));
            }
            lot = new ParkingLot(areas, history);
            reports = new ReportService(reportList);
            System.out.println("Loaded saved data from " + file);
        } catch (Exception e) {
            System.out.println("Could not read " + file + " (" + e.getMessage() + "). Starting empty.");
            lot = new ParkingLot();
            reports = new ReportService();
        }
    }

    @SuppressWarnings("unchecked")
    private ParkingArea areaFromMap(Map<String, Object> map) {
        List<ParkingSpot> spots = new ArrayList<>();
        for (Object item : (List<Object>) map.get("spots")) {
            Map<String, Object> spotMap = (Map<String, Object>) item;
            Vehicle vehicle = null;
            Map<String, Object> v = (Map<String, Object>) spotMap.get("vehicle");
            if (v != null) {
                vehicle = VehicleFactory.create((String) v.get("type"), (String) v.get("plate"),
                        Instant.parse((String) v.get("timeIn")));
            }
            spots.add(new ParkingSpot(((Number) spotMap.get("id")).intValue(), vehicle));
        }
        return new ParkingArea(((Number) map.get("id")).intValue(), (String) map.get("name"),
                (String) map.get("layout"), spots);
    }

    private HistoryRecord recordFromMap(Map<String, Object> m) {
        String timeOut = (String) m.get("timeOut");
        return new HistoryRecord(((Number) m.get("id")).longValue(), (String) m.get("plate"), (String) m.get("type"),
                ((Number) m.get("areaId")).intValue(), (String) m.get("area"), (String) m.get("spot"),
                Instant.parse((String) m.get("timeIn")), timeOut == null ? null : Instant.parse(timeOut));
    }

    private Report reportFromMap(Map<String, Object> m) {
        return new Report(((Number) m.get("id")).longValue(), (String) m.get("type"), (String) m.get("description"),
                Instant.parse((String) m.get("createdAt")), (String) m.get("status"));
    }

    /* ------------------------------ save ------------------------------ */

    public void save() {
        List<Object> areas = new ArrayList<>();
        for (ParkingArea area : lot.getAreas()) {
            areas.add(area.toMap(true));
        }
        List<Object> history = new ArrayList<>();
        for (HistoryRecord record : lot.getHistory()) {
            history.add(record.toMap());
        }
        List<Object> reportList = new ArrayList<>();
        for (Report report : reports.listOldestFirst()) {
            reportList.add(report.toMap());
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("areas", areas);
        root.put("history", history);
        root.put("reports", reportList);

        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, Json.stringify(root), StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING); // write first, then swap: never half-saved
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
}
