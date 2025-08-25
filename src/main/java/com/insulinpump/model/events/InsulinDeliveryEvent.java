package com.insulinpump.model.events;

import java.time.LocalDateTime;

public class InsulinDeliveryEvent {
    private float amount;
    private LocalDateTime timestamp;
    private float glucoseLevel;

    public InsulinDeliveryEvent(float amount, float glucoseLevel) {
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.glucoseLevel = glucoseLevel;
    }

    public InsulinDeliveryEvent(float amount, LocalDateTime timestamp, float glucoseLevel) {
        this.amount = amount;
        this.timestamp = timestamp;
        this.glucoseLevel = glucoseLevel;
    }

    public float getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public float getGlucoseLevel() {
        return glucoseLevel;
    }

    @Override
    public String toString() {
        return "InsulinDeliveryEvent{" +
                "amount=" + amount +
                " units, timestamp=" + timestamp +
                ", glucoseLevel=" + glucoseLevel +
                " mg/dL}";
    }
} 