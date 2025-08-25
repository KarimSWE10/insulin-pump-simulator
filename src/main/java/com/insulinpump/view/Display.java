package com.insulinpump.view;

import com.insulinpump.model.Dose;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Display {
    private LocalDateTime time;
    private Dose lastDose;
    private final List<String> messages;
    private int currentMessageIndex;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public Display() {
        this.time = LocalDateTime.now();
        this.lastDose = new Dose(0);
        this.messages = new ArrayList<>();
        this.currentMessageIndex = 0;
    }
    
    public void updateTime() {
        time = LocalDateTime.now();
    }
    
    public void updateLastDose(Dose dose) {
        if (dose != null) {
            this.lastDose = dose;
        }
    }
    
    public void addMessage(String message) {
        messages.add(message);
        
        // Keep only the last 10 messages
        if (messages.size() > 10) {
            messages.remove(0);
        }
    }
    
    public void clearMessages() {
        messages.clear();
    }
    
    public void displayMessages() {
        System.out.println("\n===== MESSAGES =====");
        if (messages.isEmpty()) {
            System.out.println("No messages");
        } else {
            // Display current message
            String currentMessage = messages.get(currentMessageIndex);
            System.out.println(currentMessage);
            
            // Update index for next display (cycle through messages)
            currentMessageIndex = (currentMessageIndex + 1) % messages.size();
        }
    }
    
    public void displayClockTime() {
        updateTime();
        System.out.println("\n===== CLOCK =====");
        System.out.println("Date: " + time.format(DATE_FORMATTER));
        System.out.println("Time: " + time.format(TIME_FORMATTER));
    }
    
    public void displayLastDose() {
        System.out.println("\n===== LAST DOSE =====");
        if (lastDose.getAmount() > 0) {
            System.out.println(String.format("%.2f units at %s", 
                    lastDose.getAmount(), 
                    lastDose.getTimestamp().format(TIME_FORMATTER)));
        } else {
            System.out.println("No recent dose");
        }
    }
    
    public void displaySystemStatus(String status, float glucoseLevel, float reservoirLevel, float cumulativeDose) {
        System.out.println("\n===== SYSTEM STATUS =====");
        System.out.println("State: " + status);
        System.out.println(String.format("Current Glucose: %.1f mg/dL", glucoseLevel));
        System.out.println(String.format("Reservoir Level: %.1f mL", reservoirLevel));
        System.out.println(String.format("Cumulative Daily Dose: %.2f units", cumulativeDose));
    }
    
    public String getCurrentTimeString() {
        updateTime();
        return time.format(TIME_FORMATTER);
    }
    
    public LocalDateTime getTime() {
        return time;
    }
} 