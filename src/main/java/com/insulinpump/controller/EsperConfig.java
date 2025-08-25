package com.insulinpump.controller;

import com.espertech.esper.client.*;
import com.insulinpump.model.events.BloodSugarReadingEvent;
import com.insulinpump.model.events.InsulinDeliveryEvent;
import com.insulinpump.model.events.AlarmEvent;

import java.io.InputStream;

public class EsperConfig {
    
    private EPServiceProvider epService;
    
    public EsperConfig() {
        Configuration config = new Configuration();
        // Changed from config.configure(getConfigStream()) to use the default configuration
        // instead of trying to parse the XML directly from the InputStream
        
        // Register event types programmatically since we're not using XML config
        config.addEventType(BloodSugarReadingEvent.class);
        config.addEventType(InsulinDeliveryEvent.class);
        config.addEventType(AlarmEvent.class);
        
        epService = EPServiceProviderManager.getDefaultProvider(config);
    }
    
    private InputStream getConfigStream() {
        return EsperConfig.class.getClassLoader().getResourceAsStream("esper-config.xml");
    }
    
    public EPServiceProvider getEpService() {
        return epService;
    }
    
    public void createCriticalBloodSugarStatement(UpdateListener listener) {
        String epl = "select * from BloodSugarReadingEvent "
                   + "where glucoseLevel > 250.0 or glucoseLevel < 50.0";
        EPStatement statement = epService.getEPAdministrator().createEPL(epl);
        statement.addListener(listener);
    }
    
    public void createHighBloodSugarStatement(UpdateListener listener) {
        String epl = "select * from BloodSugarReadingEvent "
                   + "where glucoseLevel > 180.0 and glucoseLevel <= 250.0";
        EPStatement statement = epService.getEPAdministrator().createEPL(epl);
        statement.addListener(listener);
    }
    
    public void createLowBloodSugarStatement(UpdateListener listener) {
        String epl = "select * from BloodSugarReadingEvent "
                   + "where glucoseLevel < 70.0 and glucoseLevel >= 50.0";
        EPStatement statement = epService.getEPAdministrator().createEPL(epl);
        statement.addListener(listener);
    }
    
    public void createRapidChangeStatement(UpdateListener listener) {
        String epl = "select * from BloodSugarReadingEvent "
                   + "where Math.abs(glucoseLevel - previousGlucoseLevel) > 30.0";
        EPStatement statement = epService.getEPAdministrator().createEPL(epl);
        statement.addListener(listener);
    }
    
    public void createInsulinDeliveryStatement(UpdateListener listener) {
        String epl = "select * from InsulinDeliveryEvent "
                   + "where amount > 0";
        EPStatement statement = epService.getEPAdministrator().createEPL(epl);
        statement.addListener(listener);
    }
    
    public void createAlarmStatement(UpdateListener listener) {
        String epl = "select * from AlarmEvent";
        EPStatement statement = epService.getEPAdministrator().createEPL(epl);
        statement.addListener(listener);
    }
    
    // Example for time-window aggregation
    public void createAverageGlucoseStatement(UpdateListener listener) {
        String epl = "select avg(glucoseLevel) as avgGlucose "
                   + "from BloodSugarReadingEvent.win:time(30 minutes)";
        EPStatement statement = epService.getEPAdministrator().createEPL(epl);
        statement.addListener(listener);
    }
    
    // Process events
    public void processEvent(Object event) {
        epService.getEPRuntime().sendEvent(event);
    }
} 