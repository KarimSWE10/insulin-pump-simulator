package com.insulinpump.model.events;

import java.time.LocalDateTime;

public class AlarmEvent {
    public enum AlarmType {
        HIGH_GLUCOSE("HIGH GLUCOSE"),
        LOW_GLUCOSE("LOW GLUCOSE"),
        RESERVOIR_LOW("RESERVOIR LOW"),
        SYSTEM_ERROR("SYSTEM ERROR");

        private final String displayName;

        AlarmType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private AlarmType type;
    private String message;
    private LocalDateTime timestamp;
    private boolean acknowledged;

    public AlarmEvent(AlarmType type, String message) {
        this.type = type;
        this.message = message;
        this.timestamp = LocalDateTime.now();
        this.acknowledged = false;
    }

    public AlarmEvent(AlarmType type, String message, LocalDateTime timestamp) {
        this.type = type;
        this.message = message;
        this.timestamp = timestamp;
        this.acknowledged = false;
    }

    public AlarmType getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public boolean isAcknowledged() {
        return acknowledged;
    }

    public void acknowledge() {
        this.acknowledged = true;
    }

    @Override
    public String toString() {
        return "AlarmEvent{" +
                "type=" + type.getDisplayName() +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                ", acknowledged=" + acknowledged +
                '}';
    }
} 