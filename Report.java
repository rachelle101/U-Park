package upark.model;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Report
 * An incident or complaint sent by a visitor (accident, blocked spot, ...).
 * The constructor checks the data, so a Report can never hold invalid values.
 */
public class Report {
    public static final List<String> TYPES =
            List.of("Accident", "Illegal parking", "Blocked spot", "Damaged facility", "Lost item", "Other");

    private final long id;
    private final String type;
    private final String description;
    private final Instant createdAt;
    private String status; // "Open" or "Resolved"

    public Report(long id, String type, String description, Instant createdAt, String status) {
        if (!TYPES.contains(type)) {
            throw new IllegalArgumentException("Please choose a valid report type.");
        }
        if (description == null || description.trim().length() < 10) {
            throw new IllegalArgumentException("Description must be at least 10 characters.");
        }
        if (description.trim().length() > 300) {
            throw new IllegalArgumentException("Description must be 300 characters or less.");
        }
        this.id = id;
        this.type = type;
        this.description = description.trim();
        this.createdAt = createdAt;
        this.status = status;
    }

    public long getId() { return id; }

    public void resolve() {
        status = "Resolved";
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("type", type);
        map.put("description", description);
        map.put("createdAt", createdAt.toString());
        map.put("status", status);
        return map;
    }
}
