package upark.model;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * HistoryRecord
 * One row in the Parking History table: who parked where, and when.
 * timeOut is null while the vehicle is still parked.
 */
public class HistoryRecord {
    private final long id;
    private String plate;
    private String type;
    private final int areaId;
    private final String areaName;
    private final String spotLabel;
    private final Instant timeIn;
    private Instant timeOut;

    public HistoryRecord(long id, String plate, String type, int areaId, String areaName,
                         String spotLabel, Instant timeIn, Instant timeOut) {
        this.id = id;
        this.plate = plate;
        this.type = type;
        this.areaId = areaId;
        this.areaName = areaName;
        this.spotLabel = spotLabel;
        this.timeIn = timeIn;
        this.timeOut = timeOut;
    }

    public long getId() { return id; }
    public String getPlate() { return plate; }
    public String getType() { return type; }
    public int getAreaId() { return areaId; }
    public String getAreaName() { return areaName; }
    public String getSpotLabel() { return spotLabel; }
    public Instant getTimeIn() { return timeIn; }
    public Instant getTimeOut() { return timeOut; }
    public boolean isStillParked() { return timeOut == null; }

    public void setPlate(String plate) { this.plate = plate; }
    public void setType(String type) { this.type = type; }
    public void setTimeOut(Instant timeOut) { this.timeOut = timeOut; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("plate", plate);
        map.put("type", type);
        map.put("areaId", areaId);
        map.put("area", areaName);
        map.put("spot", spotLabel);
        map.put("timeIn", timeIn.toString());
        map.put("timeOut", timeOut == null ? null : timeOut.toString());
        return map;
    }
}
