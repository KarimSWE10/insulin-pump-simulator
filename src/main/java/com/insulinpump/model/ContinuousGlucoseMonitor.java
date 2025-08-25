package com.insulinpump.model;

import com.insulinpump.model.events.BloodSugarReadingEvent;
import java.util.Random;

public class ContinuousGlucoseMonitor {
    
    private float glucoseLevel;
    private float previousGlucoseLevel;
    private final Random random;
    
    // Thresholds for glucose levels
    private static final float CRITICAL_LOW = 50.0f;  // mg/dL
    private static final float CRITICAL_HIGH = 250.0f; // mg/dL
    
    public ContinuousGlucoseMonitor() {
        this.random = new Random();
        
        // Initialize with a normal glucose level between 80-120 mg/dL
        this.glucoseLevel = 80.0f + random.nextFloat() * 40.0f;
        this.previousGlucoseLevel = this.glucoseLevel;
    }
    
    public BloodSugarReadingEvent measureGlucose() {
        // Save current reading as previous before updating
        previousGlucoseLevel = glucoseLevel;
        
        // Simulate a glucose reading
        simulateGlucoseChange();
        
        // Create and return a blood sugar reading event
        return new BloodSugarReadingEvent(glucoseLevel, previousGlucoseLevel);
    }
    
    private void simulateGlucoseChange() {
        // Simulate a change in glucose level
        // In a real system, this would get data from an actual glucose sensor
        
        // Generate a random change between -10 and +10 mg/dL
        float change = (random.nextFloat() * 20.0f) - 10.0f;
        
        // Apply the change
        glucoseLevel += change;
        
        // Ensure glucose level stays within realistic bounds
        glucoseLevel = Math.max(40.0f, Math.min(300.0f, glucoseLevel));
    }
    
    public float getGlucoseLevel() {
        return glucoseLevel;
    }
    
    public float getPreviousGlucoseLevel() {
        return previousGlucoseLevel;
    }
    
    public boolean isGlucoseCriticallyLow() {
        return glucoseLevel <= CRITICAL_LOW;
    }
    
    public boolean isGlucoseCriticallyHigh() {
        return glucoseLevel >= CRITICAL_HIGH;
    }
} 