package upark.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * ParkingLot
 * The whole parking system: 3 areas + the parking history.
 * All the parking RULES live here (no double parking, same plate cannot park twice, ...).
 */
public class ParkingLot {
    private final List<ParkingArea> areas;
    private final List<HistoryRecord> history; // newest first

    /** A fresh lot: every spot is available and the history is empty. */
    public ParkingLot() {
        areas = new ArrayList<>();
        areas.add(ParkingArea.create(1, "Area 1", "rows", 20));
        areas.add(ParkingArea.create(2, "Area 2", "garden", 28));
        areas.add(ParkingArea.create(3, "Area 3", "campus", 40));
        history = new ArrayList<>();
    }

    /** Used when the saved data is loaded from the JSON file. */
    public ParkingLot(List<ParkingArea> areas, List<HistoryRecord> history) {
        this.areas = areas;
        this.history = history;
    }

    public List<ParkingArea> getAreas() {
        return areas;
    }

    public List<HistoryRecord> getHistory() {
        return history;
    }

    public ParkingArea getArea(int areaId) {
        for (ParkingArea area : areas) {
            if (area.getId() == areaId) {
                return area;
            }
        }
        throw new IllegalArgumentException("Area " + areaId + " does not exist.");
    }

    /** Park a vehicle in a free spot and write it in the history. */
    public Vehicle checkIn(int areaId, int spotId, String type, String plate) {
        Vehicle vehicle = VehicleFactory.create(type, plate, Instant.now());
        checkNotParkedAnywhere(vehicle.getPlate(), null);

        ParkingArea area = getArea(areaId);
        ParkingSpot spot = area.getSpot(spotId);
        spot.park(vehicle); // the spot checks if it is free

        history.add(0, new HistoryRecord(nextRecordId(), vehicle.getPlate(), vehicle.getType(),
                area.getId(), area.getName(), spot.getLabel(), vehicle.getTimeIn(), null));
        return vehicle;
    }

    /** Take the vehicle out of its spot and write the time out. */
    public Vehicle checkOut(int areaId, int spotId) {
        ParkingSpot spot = getArea(areaId).getSpot(spotId);
        Vehicle vehicle = spot.release();

        for (HistoryRecord record : history) {
            if (record.isStillParked() && record.getPlate().equals(vehicle.getPlate())) {
                record.setTimeOut(Instant.now());
                break;
            }
        }
        return vehicle;
    }

    /** Fix a typo in the plate number or the vehicle type of a record. */
    public HistoryRecord updateRecord(long recordId, String plate, String type) {
        HistoryRecord record = findRecord(recordId);
        Vehicle updated = VehicleFactory.create(type, plate, record.getTimeIn());

        if (record.isStillParked()) {
            ParkingSpot spot = getArea(record.getAreaId())
                    .getSpot(Integer.parseInt(record.getSpotLabel().substring(1)));
            checkNotParkedAnywhere(updated.getPlate(), spot);
            spot.release();
            spot.park(updated);
        }
        record.setPlate(updated.getPlate());
        record.setType(updated.getType());
        return record;
    }

    /* ---------------- private helpers ---------------- */

    private HistoryRecord findRecord(long recordId) {
        for (HistoryRecord record : history) {
            if (record.getId() == recordId) {
                return record;
            }
        }
        throw new IllegalArgumentException("That record no longer exists.");
    }

    /** Throws an error if the plate is already parked somewhere (except in `ignoreSpot`). */
    private void checkNotParkedAnywhere(String plate, ParkingSpot ignoreSpot) {
        for (ParkingArea area : areas) {
            ParkingSpot spot = area.findSpotByPlate(plate);
            if (spot != null && spot != ignoreSpot) {
                throw new IllegalStateException(plate + " is already parked in " + area.getName() + ", " + spot.getLabel() + ".");
            }
        }
    }

    /** Records are never deleted, so the next id is the highest id + 1. */
    private long nextRecordId() {
        long highest = 0;
        for (HistoryRecord record : history) {
            highest = Math.max(highest, record.getId());
        }
        return highest + 1;
    }
}
