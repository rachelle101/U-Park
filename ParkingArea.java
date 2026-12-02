package upark.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ParkingArea
 * A group of parking spots (Area 1, Area 2, Area 3).
 * Composition: an area is made of many ParkingSpot objects.
 */
public class ParkingArea {
    private final int id;
    private final String name;
    private final String layout; // "rows", "garden" or "campus" (tells the website which map to draw)
    private final List<ParkingSpot> spots;

    public ParkingArea(int id, String name, String layout, List<ParkingSpot> spots) {
        this.id = id;
        this.name = name;
        this.layout = layout;
        this.spots = spots;
    }

    /** A brand-new area with `count` empty spots. */
    public static ParkingArea create(int id, String name, String layout, int count) {
        List<ParkingSpot> spots = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            spots.add(new ParkingSpot(i, null));
        }
        return new ParkingArea(id, name, layout, spots);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ParkingSpot getSpot(int spotId) {
        for (ParkingSpot spot : spots) {
            if (spot.getId() == spotId) {
                return spot;
            }
        }
        throw new IllegalArgumentException("Spot S" + spotId + " does not exist in " + name + ".");
    }

    public ParkingSpot findSpotByPlate(String plate) {
        for (ParkingSpot spot : spots) {
            if (!spot.isAvailable() && spot.getVehicle().getPlate().equals(plate)) {
                return spot;
            }
        }
        return null;
    }

    public Map<String, Object> toMap(boolean showPlates) {
        List<Object> spotList = new ArrayList<>();
        for (ParkingSpot spot : spots) {
            spotList.add(spot.toMap(showPlates));
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("name", name);
        map.put("layout", layout);
        map.put("spots", spotList);
        return map;
    }
}
