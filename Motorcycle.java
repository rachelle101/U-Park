package upark.model;

import java.time.Instant;

public class Motorcycle extends Vehicle {
    public Motorcycle(String plate, Instant timeIn) {
        super(plate, timeIn);
    }

    @Override
    public String getType() {
        return "Motorcycle";
    }
}
