package com.insulinpump.model;

public class Reservoir {
    private float level;
    private static final float MAX_CAPACITY = 100.0f; // 100 mL capacity
    private static final float LOW_THRESHOLD = 10.0f; // Alert when below 10 mL
    
    public Reservoir() {
        this.level = MAX_CAPACITY;
    }
    
    public Reservoir(float initialLevel) {
        this.level = Math.min(initialLevel, MAX_CAPACITY);
    }
    
    public float getLevel() {
        return level;
    }
    
    public boolean isLow() {
        return level <= LOW_THRESHOLD;
    }
    
    public boolean isEmpty() {
        return level <= 0;
    }
    
    public void decreaseLevel(float amount) {
        if (amount > 0) {
            level = Math.max(0, level - amount);
        }
    }
    
    public void replace() {
        level = MAX_CAPACITY;
    }
    
    @Override
    public String toString() {
        return String.format("Reservoir level: %.2f mL", level);
    }
} 