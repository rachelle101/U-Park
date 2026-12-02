package upark.model;

import java.time.Instant;

public class Van extends Vehicle {
    public Van(String plate, Instant timeIn) {
        super(plate, timeIn);
    }

    @Override
    public String getType() {
        return "Van";
    }
}
