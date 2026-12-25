package model;

import java.time.LocalDateTime;

/**
 * Lop dai dien cho mot su kien.
 * Tuong ung voi bang dbo.events trong SQL Server.
 */
public class Event {
    private int eventId;
    private String eventName;
    private String description;
    private String location;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public Event() {
    }

    public Event(int eventId, String eventName, String description, String location,
                 LocalDateTime startTime, LocalDateTime endTime) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.description = description;
        this.location = location;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // --- GETTER & SETTER ---
    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    /**
     * Tu dong tinh trang thai su kien dua tren thoi gian hien tai.
     * - UPCOMING: Chua den gio bat dau
     * - ONGOING:  Dang dien ra
     * - ENDED:    Da ket thuc
     */
    public String getStatus() {
        LocalDateTime now = LocalDateTime.now();
        if (startTime == null || endTime == null) {
            return "UNKNOWN";
        }
        if (now.isBefore(startTime)) {
            return "UPCOMING";
        } else if (now.isAfter(endTime)) {
            return "ENDED";
        } else {
            return "ONGOING";
        }
    }

    @Override
    public String toString() {
        return eventName + " [" + getStatus() + "]";
    }
}