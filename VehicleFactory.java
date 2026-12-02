package upark.model;

import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;

/**
 * VehicleFactory
 * Creates the correct Vehicle (Car, Motorcycle or Van) from a type name like "Car".
 * It also holds the plate number rule, so the rule is written in ONE place.
 */
public class VehicleFactory {
    public static final List<String> TYPES = List.of("Car", "Motorcycle", "Van");

    /** Valid plates look like ABC 1234, AB-123 or NBA2851. */
    public static final String PLATE_PATTERN = "^[A-Za-z]{2,3}\\s?-?\\d{3,4}$";
    public static final String PLATE_MESSAGE = "Use a format like ABC 1234 or NBA2851.";

    private static final Pattern PLATE = Pattern.compile(PLATE_PATTERN);

    /** "nba 2851" -> "NBA2851" */
    public static String cleanPlate(String plate) {
        return plate.toUpperCase().replaceAll("[\\s-]", "");
    }

    public static Vehicle create(String type, String plate, Instant timeIn) {
        if (plate == null || !PLATE.matcher(plate.trim()).matches()) {
            throw new IllegalArgumentException(PLATE_MESSAGE);
        }
        switch (String.valueOf(type)) {
            case "Car":
                return new Car(plate, timeIn);
            case "Motorcycle":
                return new Motorcycle(plate, timeIn);
            case "Van":
                return new Van(plate, timeIn);
            default:
                throw new IllegalArgumentException("Unknown vehicle type: " + type);
        }
    }
}
