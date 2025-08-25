package com.insulinpump.model;

import com.insulinpump.model.events.BloodSugarReadingEvent;
import com.insulinpump.model.events.InsulinDeliveryEvent;
import com.insulinpump.model.events.AlarmEvent;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PumpSystem {
    private SystemState systemState;
    private ContinuousGlucoseMonitor glucoseMonitor;
    private InsulinSensor insulinSensor;
    private Reservoir reservoir;
    private Alarm alarm;
    
    private Dose lastDose;
    private float cumulativeDailyDose;
    private LocalDate lastResetDate;
    private List<Dose> doseHistory;
    
    private boolean running;
    
    public PumpSystem() {
        this.systemState = new SystemState();
        this.glucoseMonitor = new ContinuousGlucoseMonitor();
        this.insulinSensor = new InsulinSensor();
        this.reservoir = new Reservoir();
        this.alarm = new Alarm();
        
        this.lastDose = new Dose(0);
        this.cumulativeDailyDose = 0.0f;
        this.lastResetDate = LocalDate.now();
        this.doseHistory = new ArrayList<>();
        
        this.running = false;
    }
    
    public void initialize() {
        systemState.transitionTo(SystemState.State.INITIALIZING);
        if (runSelfTest()) {
            systemState.transitionTo(SystemState.State.MEASURING_BLOOD_SUGAR);
            running = true;
        } else {
            alarm.initiate(AlarmEvent.AlarmType.SYSTEM_ERROR, "Self-test failed");
            systemState.transitionTo(SystemState.State.ALARMING);
        }
    }
    
    public boolean runSelfTest() {
        // Simulate self-test
        // In a real system, this would check sensors, pump mechanism, etc.
        return true;
    }
    
    public BloodSugarReadingEvent measureBloodSugar() {
        systemState.transitionTo(SystemState.State.MEASURING_BLOOD_SUGAR);
        BloodSugarReadingEvent readingEvent = glucoseMonitor.measureGlucose();
        
        // Check if glucose level is critically high or low
        if (glucoseMonitor.isGlucoseCriticallyHigh()) {
            alarm.initiate(AlarmEvent.AlarmType.HIGH_GLUCOSE, 
                    "Blood sugar critically high: " + readingEvent.getGlucoseLevel() + " mg/dL");
            systemState.transitionTo(SystemState.State.ALARMING);
        } else if (glucoseMonitor.isGlucoseCriticallyLow()) {
            alarm.initiate(AlarmEvent.AlarmType.LOW_GLUCOSE, 
                    "Blood sugar critically low: " + readingEvent.getGlucoseLevel() + " mg/dL");
            systemState.transitionTo(SystemState.State.ALARMING);
        } else {
            systemState.transitionTo(SystemState.State.COMPUTING_DOSE);
        }
        
        return readingEvent;
    }
    
    public float computeInsulinDose() {
        systemState.transitionTo(SystemState.State.COMPUTING_DOSE);
        float glucoseLevel = glucoseMonitor.getGlucoseLevel();
        float previousGlucoseLevel = glucoseMonitor.getPreviousGlucoseLevel();
        
        float computedDose = insulinSensor.computeDose(glucoseLevel, previousGlucoseLevel);
        float safetyConstrainedDose = applySafetyConstraint(computedDose);
        
        systemState.transitionTo(SystemState.State.DELIVERING_INSULIN);
        return safetyConstrainedDose;
    }
    
    public float applySafetyConstraint(float proposedDose) {
        // 1. Check max single dose
        float safeDose = Math.min(proposedDose, Dose.MAX_SINGLE_DOSE);
        
        // 2. Check if this would exceed max daily dose
        if (cumulativeDailyDose + safeDose > Dose.MAX_DAILY_CUMULATIVE_DOSE) {
            safeDose = Math.max(0, Dose.MAX_DAILY_CUMULATIVE_DOSE - cumulativeDailyDose);
            
            // Alert if we're hitting daily limit
            if (safeDose == 0) {
                alarm.initiate(AlarmEvent.AlarmType.SYSTEM_ERROR, 
                        "Daily insulin limit reached. No more insulin will be delivered today.");
                systemState.transitionTo(SystemState.State.ALARMING);
            }
        }
        
        // 3. Check if we have enough insulin in reservoir
        if (safeDose > 0 && reservoir.isEmpty()) {
            alarm.initiate(AlarmEvent.AlarmType.RESERVOIR_LOW, "Reservoir is empty");
            systemState.transitionTo(SystemState.State.ALARMING);
            return 0;
        }
        
        if (safeDose > 0 && safeDose > reservoir.getLevel()) {
            safeDose = reservoir.getLevel();
        }
        
        return safeDose;
    }
    
    public InsulinDeliveryEvent deliverInsulin(float dose) {
        if (dose > 0 && !reservoir.isEmpty()) {
            // Create a new dose record
            lastDose = new Dose(dose);
            doseHistory.add(lastDose);
            
            // Update cumulative daily dose
            cumulativeDailyDose += dose;
            
            // Decrease reservoir level
            reservoir.decreaseLevel(dose);
            
            // Check if reservoir is low after this delivery
            if (reservoir.isLow()) {
                alarm.initiate(AlarmEvent.AlarmType.RESERVOIR_LOW, 
                        "Reservoir low: " + reservoir.getLevel() + " mL remaining");
                systemState.transitionTo(SystemState.State.ALARMING);
            } else {
                systemState.transitionTo(SystemState.State.DISPLAYING_INFO);
            }
            
            return new InsulinDeliveryEvent(dose, glucoseMonitor.getGlucoseLevel());
        } else {
            systemState.transitionTo(SystemState.State.DISPLAYING_INFO);
            return new InsulinDeliveryEvent(0, glucoseMonitor.getGlucoseLevel());
        }
    }
    
    public void resetSystem() {
        systemState.transitionTo(SystemState.State.RESETTING_SYSTEM);
        
        // Reset all components to initial state
        this.cumulativeDailyDose = 0.0f;
        this.lastResetDate = LocalDate.now();
        
        systemState.transitionTo(SystemState.State.IDLE);
        this.running = false;
    }
    
    public void resetDailyDose() {
        systemState.transitionTo(SystemState.State.RESETTING_DAILY);
        
        // Reset cumulative dose
        this.cumulativeDailyDose = 0.0f;
        this.lastResetDate = LocalDate.now();
        
        systemState.transitionTo(SystemState.State.MEASURING_BLOOD_SUGAR);
    }
    
    public void replaceReservoir() {
        systemState.transitionTo(SystemState.State.REPLACING_RESERVOIR);
        
        // Replace reservoir
        reservoir.replace();
        
        systemState.transitionTo(SystemState.State.MEASURING_BLOOD_SUGAR);
    }
    
    public void acknowledgeAlarm() {
        if (systemState.getCurrentState() == SystemState.State.ALARMING) {
            alarm.acknowledge();
            systemState.returnFromAlarming();
        }
    }
    
    // Check if a daily reset is needed
    public boolean needsDailyReset() {
        LocalDate today = LocalDate.now();
        return !today.equals(lastResetDate);
    }
    
    // Getters
    public SystemState getSystemState() {
        return systemState;
    }
    
    public ContinuousGlucoseMonitor getGlucoseMonitor() {
        return glucoseMonitor;
    }
    
    public Reservoir getReservoir() {
        return reservoir;
    }
    
    public Alarm getAlarm() {
        return alarm;
    }
    
    public Dose getLastDose() {
        return lastDose;
    }
    
    public float getCumulativeDailyDose() {
        return cumulativeDailyDose;
    }
    
    public boolean isRunning() {
        return running;
    }
    
    public List<Dose> getDoseHistory() {
        return new ArrayList<>(doseHistory);
    }
} 