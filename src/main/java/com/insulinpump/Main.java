package com.insulinpump;

import com.insulinpump.controller.PumpSystemController;
import java.util.Scanner;

public class Main {
    
    private static PumpSystemController controller;
    
    public static void main(String[] args) {
        System.out.println("Starting Automated Insulin Pump System");
        System.out.println("=====================================");
        
        // Create and initialize controller
        controller = new PumpSystemController();
        controller.initialize();
        
        // Interactive command interface
        startCommandInterface();
    }
    
    private static void startCommandInterface() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        
        System.out.println("\nCommand Interface:");
        System.out.println("  - a: Acknowledge alarm");
        System.out.println("  - r: Replace reservoir");
        System.out.println("  - s: Reset system");
        System.out.println("  - q: Quit");
        
        while (running) {
            System.out.print("\nEnter command: ");
            String command = scanner.nextLine().trim().toLowerCase();
            
            switch (command) {
                case "a":
                    controller.acknowledgeAlarm();
                    break;
                case "r":
                    controller.replaceReservoir();
                    break;
                case "s":
                    controller.resetSystem();
                    controller.initialize();
                    break;
                case "q":
                    running = false;
                    shutdown();
                    break;
                default:
                    System.out.println("Unknown command. Try again.");
                    break;
            }
        }
        
        scanner.close();
    }
    
    private static void shutdown() {
        System.out.println("Shutting down...");
        controller.shutdown();
        System.out.println("System shutdown complete. Goodbye!");
    }
} 