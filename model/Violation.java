package model;

import java.time.LocalDateTime;

public class Violation {
    private String id;
    private String attemptId;
    private LocalDateTime timestamp;
    private String type; // TAB_SWITCH, LOSE_FOCUS, SHORTCUT_BLOCK
    private String details;

    public Violation() {}

    public Violation(String id, String attemptId, String type, String details) {
        this.id = id;
        this.attemptId = attemptId;
        this.timestamp = LocalDateTime.now();
        this.type = type;
        this.details = details;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAttemptId() { return attemptId; }
    public void setAttemptId(String attemptId) { this.attemptId = attemptId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
