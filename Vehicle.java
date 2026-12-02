package upark.model;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Vehicle (abstract)
 * ------------------
 * A vehicle that can be parked. Car, Motorcycle and Van extend this class.
 *
 * OOP used here:
 *  - Abstraction  : you cannot write "new Vehicle()", only Car, Motorcycle or Van.
 *  - Encapsulation: plate and timeIn are private. Other classes use the getters.
 *  - Inheritance / Polymorphism: each child class answers getType() in its own way.
 *
 * Parking at U Park is FREE, so there are no fees or rates in this class.
 */
public abstract class Vehicle {
    private final String plate;
    private final Instant timeIn;

    protected Vehicle(String plate, Instant timeIn) {
        this.plate = VehicleFactory.cleanPlate(plate);
        this.timeIn = timeIn;
    }

    public String getPlate() {
        return plate;
    }

    public Instant getTimeIn() {
        return timeIn;
    }

    /** "Car", "Motorcycle" or "Van". Every child class must write its own. */
    public abstract String getType();

    /** Turns the vehicle into data for JSON. Guests never get to see plate numbers. */
    public Map<String, Object> toMap(boolean showPlate) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("type", getType());
        map.put("plate", showPlate ? plate : "");
        map.put("timeIn", timeIn.toString());
        return map;
    }
}
