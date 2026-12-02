package upark.model;

import java.time.Instant;

public class Car extends Vehicle {
    public Car(String plate, Instant timeIn) {
        super(plate, timeIn);
    }

    @Override
    public String getType() {
        return "Car";
    }
}
