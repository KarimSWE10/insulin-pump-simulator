package com.insulinpump.model.events;

import java.time.LocalDateTime;

public class BloodSugarReadingEvent {
    private float glucoseLevel;
    private LocalDateTime timestamp;
    private float previousGlucoseLevel;
    private LocalDateTime previousTimestamp;

    public BloodSugarReadingEvent(float glucoseLevel, float previousGlucoseLevel) {
        this.glucoseLevel = glucoseLevel;
        this.timestamp = LocalDateTime.now();
        this.previousGlucoseLevel = previousGlucoseLevel;
        this.previousTimestamp = LocalDateTime.now().minusMinutes(10); // Assuming 10 min interval
    }

    public BloodSugarReadingEvent(float glucoseLevel, LocalDateTime timestamp, 
                                  float previousGlucoseLevel, LocalDateTime previousTimestamp) {
        this.glucoseLevel = glucoseLevel;
        this.timestamp = timestamp;
        this.previousGlucoseLevel = previousGlucoseLevel;
        this.previousTimestamp = previousTimestamp;
    }

    public float getGlucoseLevel() {
        return glucoseLevel;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public float getPreviousGlucoseLevel() {
        return previousGlucoseLevel;
    }

    public LocalDateTime getPreviousTimestamp() {
        return previousTimestamp;
    }

    public float getRateOfChange() {
        if (previousTimestamp == null) {
            return 0f;
        }
        
        long secondsDiff = java.time.Duration.between(previousTimestamp, timestamp).getSeconds();
        if (secondsDiff <= 0) {
            return 0f;
        }
        
        return (glucoseLevel - previousGlucoseLevel) / secondsDiff * 60; // Rate per minute
    }

    public boolean isRising() {
        return glucoseLevel > previousGlucoseLevel;
    }

    public boolean isFalling() {
        return glucoseLevel < previousGlucoseLevel;
    }

    @Override
    public String toString() {
        return "BloodSugarReadingEvent{" +
                "glucoseLevel=" + glucoseLevel +
                ", timestamp=" + timestamp +
                ", rateOfChange=" + getRateOfChange() +
                " mg/dL per minute}";
    }
} 