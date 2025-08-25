package com.insulinpump.model;

import java.time.LocalDateTime;

public class Dose {
    private float amount;
    private LocalDateTime timestamp;
    
    public static final float MAX_SINGLE_DOSE = 5.0f; // Maximum units per single dose
    public static final float MAX_DAILY_CUMULATIVE_DOSE = 50.0f; // Maximum units per day
    
    public Dose(float amount) {
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
    }
    
    public Dose(float amount, LocalDateTime timestamp) {
        this.amount = amount;
        this.timestamp = timestamp;
    }
    
    public float getAmount() {
        return amount;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    @Override
    public String toString() {
        return String.format("%.2f units at %s", amount, timestamp);
    }
} 