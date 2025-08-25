package com.insulinpump;

import com.insulinpump.model.*;
import com.insulinpump.model.events.BloodSugarReadingEvent;
import com.insulinpump.model.events.InsulinDeliveryEvent;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class PumpSystemTest {
    
    private PumpSystem pumpSystem;
    
    @Before
    public void setUp() {
        pumpSystem = new PumpSystem();
        pumpSystem.initialize();
    }
    
    @Test
    public void testInitialization() {
        assertTrue("System should be running after initialization", pumpSystem.isRunning());
        assertEquals("System should be in MEASURING_BLOOD_SUGAR state after initialization", 
                SystemState.State.MEASURING_BLOOD_SUGAR, pumpSystem.getSystemState().getCurrentState());
    }
    
    @Test
    public void testMeasureBloodSugar() {
        BloodSugarReadingEvent event = pumpSystem.measureBloodSugar();
        
        assertNotNull("Blood sugar reading event should not be null", event);
        assertTrue("Glucose level should be within physiological range (40-300 mg/dL)", 
                event.getGlucoseLevel() >= 40 && event.getGlucoseLevel() <= 300);
    }
    
    @Test
    public void testLowGlucoseDose() {
        // Create a manual blood sugar reading below the safe minimum
        float glucoseLevel = 65.0f;
        
        // Mock the glucose monitor readings
        ContinuousGlucoseMonitor monitor = pumpSystem.getGlucoseMonitor();
        
        // Compute dose using the insulin sensor directly
        InsulinSensor sensor = new InsulinSensor();
        float dose = sensor.computeDose(glucoseLevel, 70.0f);
        
        // For low glucose, no insulin should be delivered
        assertEquals("No insulin should be delivered for glucose < 70 mg/dL", 0.0f, dose, 0.001);
    }
    
    @Test
    public void testHighGlucoseDose() {
        // Create a manual blood sugar reading above the safe maximum
        float glucoseLevel = 200.0f;
        
        // Compute dose using the insulin sensor directly
        InsulinSensor sensor = new InsulinSensor();
        float dose = sensor.computeDose(glucoseLevel, 180.0f);
        
        // For high glucose, insulin should be delivered
        assertTrue("Insulin should be delivered for glucose > 140 mg/dL", dose > 0.0f);
        assertTrue("Dose should be within safety constraints", 
                dose <= Dose.MAX_SINGLE_DOSE);
    }
    
    @Test
    public void testSafetyConstraints() {
        // Test max single dose constraint
        float proposedDose = Dose.MAX_SINGLE_DOSE + 2.0f; // Exceed max single dose
        float safeDose = pumpSystem.applySafetyConstraint(proposedDose);
        
        assertEquals("Dose should be limited to MAX_SINGLE_DOSE", 
                Dose.MAX_SINGLE_DOSE, safeDose, 0.001);
        
        // Test max daily cumulative dose constraint
        // Set a high cumulative dose first
        for (int i = 0; i < 10; i++) {
            pumpSystem.deliverInsulin(4.0f); // Deliver 4 units 10 times = 40 units
        }
        
        proposedDose = 15.0f; // Exceeds remaining daily allowance
        safeDose = pumpSystem.applySafetyConstraint(proposedDose);
        
        assertTrue("Dose should be constrained by remaining daily allowance",
                safeDose <= (Dose.MAX_DAILY_CUMULATIVE_DOSE - pumpSystem.getCumulativeDailyDose()));
    }
    
    @Test
    public void testReservoirOperations() {
        Reservoir reservoir = pumpSystem.getReservoir();
        float initialLevel = reservoir.getLevel();
        
        // Test reservoir decrease
        float doseAmount = 5.0f;
        reservoir.decreaseLevel(doseAmount);
        
        assertEquals("Reservoir level should decrease by dose amount", 
                initialLevel - doseAmount, reservoir.getLevel(), 0.001);
        
        // Test reservoir replacement
        reservoir.replace();
        assertEquals("Reservoir level should be max after replacement", 
                100.0f, reservoir.getLevel(), 0.001);
    }
    
    @Test
    public void testAlarmSystem() {
        Alarm alarm = pumpSystem.getAlarm();
        
        // Initially, no alarm should be active
        assertFalse("No alarm should be active initially", alarm.isActive());
        
        // Initiate an alarm
        alarm.initiate(com.insulinpump.model.events.AlarmEvent.AlarmType.HIGH_GLUCOSE, "Test alarm");
        
        // Alarm should now be active
        assertTrue("Alarm should be active after initiation", alarm.isActive());
        assertNotNull("Current alarm should not be null", alarm.getCurrentAlarm());
        
        // Acknowledge alarm
        alarm.acknowledge();
        
        // Alarm should be deactivated
        assertFalse("Alarm should be inactive after acknowledgement", alarm.isActive());
    }
} 