package com.insulinpump.model;

import com.insulinpump.model.events.AlarmEvent;

public class Alarm {
    private boolean active;
    private AlarmEvent currentAlarm;
    
    public Alarm() {
        this.active = false;
        this.currentAlarm = null;
    }
    
    public void initiate(AlarmEvent.AlarmType type, String message) {
        this.active = true;
        this.currentAlarm = new AlarmEvent(type, message);
        soundEffect();
    }
    
    public void acknowledge() {
        if (currentAlarm != null) {
            currentAlarm.acknowledge();
            this.active = false;
        }
    }
    
    public void soundEffect() {
        // In a real system, this would trigger an audible alarm
        System.out.println("\u001B[31m*** ALARM: " + getCurrentMessage() + " ***\u001B[0m");
    }
    
    public boolean isActive() {
        return active;
    }
    
    public AlarmEvent getCurrentAlarm() {
        return currentAlarm;
    }
    
    public String getCurrentMessage() {
        return currentAlarm != null ? 
                currentAlarm.getType().getDisplayName() + ": " + currentAlarm.getMessage() : 
                "No active alarm";
    }
} 