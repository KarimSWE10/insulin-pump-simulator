# Automated Insulin Pump System

A real-time system for monitoring blood sugar levels, computing insulin doses, delivering insulin, and displaying relevant information. This project is implemented as part of a university assignment for real-time systems.

## Architecture

The system follows the MVC (Model-View-Controller) architecture:

- **Model**: Core logic and data (blood sugar readings, insulin dose computation, reservoir state)
- **View**: Display (messages, last dose, clock time)
- **Controller**: Flow management and event processing with Esper

## Features

- Blood sugar monitoring every 10 minutes
- Insulin dose computation based on glucose levels
- Safety constraints on insulin delivery
- Reservoir management
- Self-test every 30 seconds
- Daily cumulative dose reset
- Real-time alerts and alarms

## Requirements

- Java 11 or higher
- Maven

## Dependencies

- Esper 5.3.0: For event processing
- SLF4J 1.7.21: For logging
- LOG4J 1.2.17: For logging implementation
- JUnit 4.13.2: For testing

## Building the Project

To build the project, run:

```
mvn clean package
```

## Running the Application

To run the application, execute:

```
java -jar target/insulin-pump-1.0-SNAPSHOT.jar
```

## Interactive Commands

The application provides a simple command interface:

- **a**: Acknowledge alarm
- **r**: Replace reservoir
- **s**: Reset system
- **q**: Quit

## Project Structure

The project follows a standard Maven directory structure:

```
insulin-pump/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── com/
│   │   │   │   ├── insulinpump/
│   │   │   │   │   ├── model/
│   │   │   │   │   │   ├── events/
│   │   │   │   │   │   │   ├── BloodSugarReadingEvent.java
│   │   │   │   │   │   │   ├── InsulinDeliveryEvent.java
│   │   │   │   │   │   │   ├── AlarmEvent.java
│   │   │   │   │   │   ├── PumpSystem.java
│   │   │   │   │   │   ├── ContinuousGlucoseMonitor.java
│   │   │   │   │   │   ├── InsulinSensor.java
│   │   │   │   │   │   ├── Reservoir.java
│   │   │   │   │   │   ├── Dose.java
│   │   │   │   │   │   ├── SystemState.java
│   │   │   │   │   │   ├── Alarm.java
│   │   │   │   │   ├── view/
│   │   │   │   │   │   ├── Display.java
│   │   │   │   │   ├── controller/
│   │   │   │   │   │   ├── PumpSystemController.java
│   │   │   │   │   │   ├── EsperConfig.java
│   │   │   │   │   ├── Main.java
│   │   ├── resources/
│   │   │   ├── esper-config.xml
│   │   │   ├── log4j.properties
│   ├── test/
│       ├── java/
│           ├── com/
│               ├── insulinpump/
│                   ├── PumpSystemTest.java
├── pom.xml
```

## System States

The system operates in the following states:

1. **Idle**: Initial state
2. **Initializing**: System startup, self-test
3. **Measuring Blood Sugar**: Continuous glucose monitoring
4. **Computing Dose**: Calculating insulin dose
5. **Delivering Insulin**: Administering insulin
6. **Displaying Info**: Showing system information
7. **Alarming**: Alert state for critical conditions
8. **Resetting System**: Full system reset
9. **Resetting Daily**: Daily cumulative dose reset
10. **Replacing Reservoir**: Reservoir replacement procedure