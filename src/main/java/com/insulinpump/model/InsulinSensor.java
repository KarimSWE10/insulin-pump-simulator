package com.insulinpump.model;

public class InsulinSensor {
    
    private static final float SAFE_MIN_GLUCOSE = 70.0f; // mg/dL
    private static final float SAFE_MAX_GLUCOSE = 140.0f; // mg/dL
    
    public InsulinSensor() {
        // Initialize sensor
    }
    
    public float computeDose(float glucoseLevel, float previousGlucoseLevel) {
        // If reading is below safe minimum, deliver no insulin
        if (glucoseLevel < SAFE_MIN_GLUCOSE) {
            return 0.0f;
        }
        
        // If in safe zone (70-140 mg/dL)
        if (glucoseLevel <= SAFE_MAX_GLUCOSE) {
            // Deliver insulin only if sugar level is rising
            if (glucoseLevel > previousGlucoseLevel) {
                // Minimal dose for rising sugar levels in safe zone
                return calculateMinimalDose(glucoseLevel, previousGlucoseLevel);
            } else {
                return 0.0f;
            }
        } 
        
        // If above recommended level (>140 mg/dL)
        else {
            // Deliver insulin unless sugar level is falling rapidly
            if (glucoseLevel < previousGlucoseLevel && 
                (previousGlucoseLevel - glucoseLevel) > 10.0f) {
                // Sugar is falling rapidly, hold on insulin
                return 0.0f;
            } else {
                // Calculate dose based on how high the glucose is
                return calculateStandardDose(glucoseLevel);
            }
        }
    }
    
    private float calculateMinimalDose(float glucoseLevel, float previousGlucoseLevel) {
        // Very small dose for rising sugar in safe zone
        float rise = glucoseLevel - previousGlucoseLevel;
        return Math.min(0.5f, rise * 0.05f);
    }
    
    private float calculateStandardDose(float glucoseLevel) {
        // Base calculation for high glucose levels
        // 0 units at 140 mg/dL, increasing to MAX_SINGLE_DOSE at 300 mg/dL and above
        float excessGlucose = glucoseLevel - SAFE_MAX_GLUCOSE;
        float rawDose = excessGlucose * 0.03f; // 0.03 units per mg/dL above target
        
        // Apply safety constraint
        return Math.min(rawDose, Dose.MAX_SINGLE_DOSE);
    }
} 