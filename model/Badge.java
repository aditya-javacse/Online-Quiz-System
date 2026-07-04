package model;

import java.time.LocalDateTime;

public class Badge {
    private String id;
    private String userId;
    private String badgeName;
    private LocalDateTime dateEarned;

    public Badge() {}

    public Badge(String id, String userId, String badgeName) {
        this.id = id;
        this.userId = userId;
        this.badgeName = badgeName;
        this.dateEarned = LocalDateTime.now();
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getBadgeName() { return badgeName; }
    public void setBadgeName(String badgeName) { this.badgeName = badgeName; }

    public LocalDateTime getDateEarned() { return dateEarned; }
    public void setDateEarned(LocalDateTime dateEarned) { this.dateEarned = dateEarned; }
}
