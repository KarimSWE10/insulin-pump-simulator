package com.insulinpump.model;

public class SystemState {
    
    public enum State {
        IDLE("Idle"), 
        INITIALIZING("Initializing"), 
        MEASURING_BLOOD_SUGAR("Measuring Blood Sugar"), 
        COMPUTING_DOSE("Computing Dose"), 
        DELIVERING_INSULIN("Delivering Insulin"), 
        DISPLAYING_INFO("Displaying Info"), 
        RESETTING_SYSTEM("Resetting System"), 
        RESETTING_DAILY("Resetting Daily"), 
        REPLACING_RESERVOIR("Replacing Reservoir"), 
        ALARMING("Alarming");
        
        private final String name;
        
        State(String name) {
            this.name = name;
        }
        
        public String getName() {
            return name;
        }
    }
    
    private State currentState;
    private State previousState; // Used for returning from ALARMING state
    
    public SystemState() {
        this.currentState = State.IDLE;
        this.previousState = State.IDLE;
    }
    
    public State getCurrentState() {
        return currentState;
    }
    
    public String getCurrentStateName() {
        return currentState.getName();
    }
    
    public void transitionTo(State nextState) {
        // Save previous state before transitioning (except when entering ALARMING)
        if (nextState != State.ALARMING) {
            this.previousState = this.currentState;
        }
        this.currentState = nextState;
    }
    
    public void returnFromAlarming() {
        if (currentState == State.ALARMING) {
            this.currentState = previousState;
        }
    }
    
    @Override
    public String toString() {
        return currentState.getName();
    }
} 