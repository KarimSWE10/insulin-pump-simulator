package com.insulinpump.controller;

import com.espertech.esper.client.EventBean;
import com.espertech.esper.client.UpdateListener;
import com.insulinpump.model.PumpSystem;
import com.insulinpump.model.SystemState;
import com.insulinpump.model.events.BloodSugarReadingEvent;
import com.insulinpump.model.events.InsulinDeliveryEvent;
import com.insulinpump.model.events.AlarmEvent;
import com.insulinpump.view.Display;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class PumpSystemController {
    
    private final PumpSystem pumpSystem;
    private final Display display;
    private final EsperConfig esperConfig;
    
    private final ScheduledExecutorService scheduledExecutor;
    
    // Time intervals for scheduled tasks (in seconds)
    private static final int BLOOD_SUGAR_MEASUREMENT_INTERVAL = 600; // Every 10 minutes
    private static final int SELF_TEST_INTERVAL = 30; // Every 30 seconds
    private static final int DISPLAY_UPDATE_INTERVAL = 5; // Every 5 seconds
    private static final int CLOCK_CHECK_INTERVAL = 60; // Every minute
    
    public PumpSystemController() {
        this.pumpSystem = new PumpSystem();
        this.display = new Display();
        this.esperConfig = new EsperConfig();
        this.scheduledExecutor = Executors.newScheduledThreadPool(4);
        
        // Set up Esper event listeners
        setupEventListeners();
    }
    
    public void initialize() {
        System.out.println("Initializing Insulin Pump System...");
        
        // Initialize the pump system
        pumpSystem.initialize();
        
        if (pumpSystem.isRunning()) {
            display.addMessage("System initialized successfully");
            
            // Start scheduled tasks
            startScheduledTasks();
        } else {
            display.addMessage("System initialization failed");
        }
    }
    
    private void setupEventListeners() {
        // Critical blood sugar listener
        esperConfig.createCriticalBloodSugarStatement(new UpdateListener() {
            @Override
            public void update(EventBean[] newEvents, EventBean[] oldEvents) {
                if (newEvents != null && newEvents.length > 0) {
                    BloodSugarReadingEvent event = (BloodSugarReadingEvent) newEvents[0].getUnderlying();
                    handleCriticalBloodSugar(event);
                }
            }
        });
        
        // High blood sugar listener
        esperConfig.createHighBloodSugarStatement(new UpdateListener() {
            @Override
            public void update(EventBean[] newEvents, EventBean[] oldEvents) {
                if (newEvents != null && newEvents.length > 0) {
                    BloodSugarReadingEvent event = (BloodSugarReadingEvent) newEvents[0].getUnderlying();
                    display.addMessage("High glucose alert: " + event.getGlucoseLevel() + " mg/dL");
                }
            }
        });
        
        // Low blood sugar listener
        esperConfig.createLowBloodSugarStatement(new UpdateListener() {
            @Override
            public void update(EventBean[] newEvents, EventBean[] oldEvents) {
                if (newEvents != null && newEvents.length > 0) {
                    BloodSugarReadingEvent event = (BloodSugarReadingEvent) newEvents[0].getUnderlying();
                    display.addMessage("Low glucose alert: " + event.getGlucoseLevel() + " mg/dL");
                }
            }
        });
        
        // Rapid change listener
        esperConfig.createRapidChangeStatement(new UpdateListener() {
            @Override
            public void update(EventBean[] newEvents, EventBean[] oldEvents) {
                if (newEvents != null && newEvents.length > 0) {
                    BloodSugarReadingEvent event = (BloodSugarReadingEvent) newEvents[0].getUnderlying();
                    display.addMessage("Rapid glucose change detected: " + 
                            Math.abs(event.getGlucoseLevel() - event.getPreviousGlucoseLevel()) + 
                            " mg/dL");
                }
            }
        });
        
        // Insulin delivery listener
        esperConfig.createInsulinDeliveryStatement(new UpdateListener() {
            @Override
            public void update(EventBean[] newEvents, EventBean[] oldEvents) {
                if (newEvents != null && newEvents.length > 0) {
                    InsulinDeliveryEvent event = (InsulinDeliveryEvent) newEvents[0].getUnderlying();
                    display.addMessage("Insulin delivered: " + event.getAmount() + " units");
                }
            }
        });
        
        // Alarm listener
        esperConfig.createAlarmStatement(new UpdateListener() {
            @Override
            public void update(EventBean[] newEvents, EventBean[] oldEvents) {
                if (newEvents != null && newEvents.length > 0) {
                    AlarmEvent event = (AlarmEvent) newEvents[0].getUnderlying();
                    display.addMessage("ALARM: " + event.getType().getDisplayName() + " - " + event.getMessage());
                }
            }
        });
    }
    
    private void startScheduledTasks() {
        // Schedule blood sugar measurement every 10 minutes
        // For demonstration, we'll use a shorter interval
        scheduledExecutor.scheduleAtFixedRate(
                this::measureBloodSugarTask, 
                0, 
                Math.min(BLOOD_SUGAR_MEASUREMENT_INTERVAL, 10), // Use shorter interval for demo
                TimeUnit.SECONDS);
        
        // Schedule self-test every 30 seconds
        scheduledExecutor.scheduleAtFixedRate(
                this::selfTestTask, 
                SELF_TEST_INTERVAL, 
                SELF_TEST_INTERVAL, 
                TimeUnit.SECONDS);
        
        // Schedule display update every 5 seconds
        scheduledExecutor.scheduleAtFixedRate(
                this::updateDisplayTask, 
                DISPLAY_UPDATE_INTERVAL, 
                DISPLAY_UPDATE_INTERVAL, 
                TimeUnit.SECONDS);
        
        // Schedule clock check every minute
        scheduledExecutor.scheduleAtFixedRate(
                this::checkClockTask, 
                CLOCK_CHECK_INTERVAL, 
                CLOCK_CHECK_INTERVAL, 
                TimeUnit.SECONDS);
    }
    
    private void measureBloodSugarTask() {
        if (pumpSystem.isRunning()) {
            // Measure blood sugar
            BloodSugarReadingEvent readingEvent = pumpSystem.measureBloodSugar();
            
            // Process event in Esper
            esperConfig.processEvent(readingEvent);
            
            // If not in alarm state, proceed with computing dose
            if (pumpSystem.getSystemState().getCurrentState() != SystemState.State.ALARMING) {
                float dose = pumpSystem.computeInsulinDose();
                InsulinDeliveryEvent deliveryEvent = pumpSystem.deliverInsulin(dose);
                
                // Process event in Esper
                esperConfig.processEvent(deliveryEvent);
                
                // Update display with last dose
                display.updateLastDose(pumpSystem.getLastDose());
            }
        }
    }
    
    private void selfTestTask() {
        if (pumpSystem.isRunning()) {
            boolean testResult = pumpSystem.runSelfTest();
            
            if (!testResult) {
                pumpSystem.getAlarm().initiate(AlarmEvent.AlarmType.SYSTEM_ERROR, "Self-test failed");
                AlarmEvent alarmEvent = pumpSystem.getAlarm().getCurrentAlarm();
                esperConfig.processEvent(alarmEvent);
            }
        }
    }
    
    private void updateDisplayTask() {
        // Update display with current information
        display.displayClockTime();
        display.displayLastDose();
        display.displayMessages();
        display.displaySystemStatus(
                pumpSystem.getSystemState().getCurrentStateName(),
                pumpSystem.getGlucoseMonitor().getGlucoseLevel(),
                pumpSystem.getReservoir().getLevel(),
                pumpSystem.getCumulativeDailyDose()
        );
    }
    
    private void checkClockTask() {
        // Check if we need to reset daily dose
        if (pumpSystem.needsDailyReset()) {
            display.addMessage("Daily reset: Cumulative dose has been reset");
            pumpSystem.resetDailyDose();
        }
        
        // In a real system, this would check if the current time is midnight
        // to reset cumulative dose. For the demo, we'll use a simpler approach
        // with needsDailyReset().
    }
    
    // Methods for handling external inputs
    
    public void handleCriticalBloodSugar(BloodSugarReadingEvent event) {
        // Create and trigger appropriate alarm
        if (event.getGlucoseLevel() > 250.0f) {
            pumpSystem.getAlarm().initiate(
                    AlarmEvent.AlarmType.HIGH_GLUCOSE, 
                    "Critical high glucose: " + event.getGlucoseLevel() + " mg/dL");
        } else if (event.getGlucoseLevel() < 50.0f) {
            pumpSystem.getAlarm().initiate(
                    AlarmEvent.AlarmType.LOW_GLUCOSE, 
                    "Critical low glucose: " + event.getGlucoseLevel() + " mg/dL");
        }
        
        // Process alarm event in Esper
        AlarmEvent alarmEvent = pumpSystem.getAlarm().getCurrentAlarm();
        if (alarmEvent != null) {
            esperConfig.processEvent(alarmEvent);
        }
    }
    
    public void acknowledgeAlarm() {
        pumpSystem.acknowledgeAlarm();
        display.addMessage("Alarm acknowledged");
    }
    
    public void replaceReservoir() {
        pumpSystem.replaceReservoir();
        display.addMessage("Reservoir replaced");
    }
    
    public void resetSystem() {
        pumpSystem.resetSystem();
        display.addMessage("System reset");
        
        // Shutdown scheduled tasks
        scheduledExecutor.shutdown();
    }
    
    public void shutdown() {
        System.out.println("Shutting down Insulin Pump System...");
        resetSystem();
        
        try {
            if (!scheduledExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduledExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduledExecutor.shutdownNow();
        }
    }
    
    // Getters
    
    public PumpSystem getPumpSystem() {
        return pumpSystem;
    }
    
    public Display getDisplay() {
        return display;
    }
} 