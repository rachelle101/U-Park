package upark.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ParkingSpot
 * One parking slot (S1, S2, ...). It can hold at most ONE vehicle.
 *
 * Encapsulation: the parked vehicle is private. It can only change through
 * park() and release(), which check the rules first (no double parking).
 */
public class ParkingSpot {
    private final int id;
    private Vehicle vehicle;

    public ParkingSpot(int id, Vehicle vehicle) {
        this.id = id;
        this.vehicle = vehicle;
    }

    public int getId() {
        return id;
    }

    public String getLabel() {
        return "S" + id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public boolean isAvailable() {
        return vehicle == null;
    }

    public void park(Vehicle newVehicle) {
        if (!isAvailable()) {
            throw new IllegalStateException(getLabel() + " is already occupied.");
        }
        vehicle = newVehicle;
    }

    public Vehicle release() {
        if (isAvailable()) {
            throw new IllegalStateException(getLabel() + " is already empty.");
        }
        Vehicle leaving = vehicle;
        vehicle = null;
        return leaving;
    }

    public Map<String, Object> toMap(boolean showPlate) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("vehicle", vehicle == null ? null : vehicle.toMap(showPlate));
        return map;
    }
}
