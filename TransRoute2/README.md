# TransRoute — Regional Transit Management System

A full-stack desktop application built with **Java 21 + JavaFX**, simulating a real-world regional transit network with buses, city shuttles, and metro trains. Built as a Java lab curriculum project covering OOP, multithreading, generics, collections, serialization, and file I/O.

## Features

- **Live fleet dashboard** — real-time TableView of all vehicles with status, driver, route, and seat info
- **Route assignment** — assign drivers and routes to any vehicle via GridPane form
- **Trip simulation** — concurrent trip progress with live ProgressBar, seat booking, and fare calculation
- **Maintenance scheduler** — schedule maintenance tasks that lock vehicles and prevent dispatch
- **Receipt export** — trip receipts and passenger manifests written to disk via BufferedWriter
- **Auto-save / load** — full FleetManager state serialized to `fleet_data.dat` on every change

## OOP Design

```
Vehicle  (abstract, Serializable)
├── IntercityBus    – fuel-based fare calculation
├── CityShuttle     – flat-rate fares
└── MetroTrain      – distance-zone pricing
```

Each vehicle type overrides `getType()`, `getConsumptionRate()`, and `calculateFare(double km)`.

## Java Concepts Covered

| Week | Concept | Where Used |
|---|---|---|
| 1 | OOP, Inheritance, Polymorphism | `Vehicle` abstract class + subclasses |
| 2 | Enums, Wrapper types | `VehicleStatus` enum |
| 3 | Interfaces, Abstract classes | `Vehicle` implements `Serializable` |
| 4 | Multithreading, Synchronization | `TripSimulator` (Runnable + synchronized methods) |
| 5 | Exception handling | Booking, route assignment, file I/O |
| 6 | Serialization, File I/O | `FleetManager` save/load, `ReceiptWriter` |
| 7 | Generics | `TripLog<T>`, `MaintenanceTask<T>` |
| 8 | Collections | `ArrayList<Vehicle>`, `HashMap<String, Route>` |

## Project Structure

```
src/main/java/com/transroute/
├── TransRouteApp.java              # JavaFX entry point
├── model/
│   ├── Vehicle.java                # Abstract base class
│   ├── IntercityBus.java
│   ├── CityShuttle.java
│   ├── MetroTrain.java
│   ├── VehicleStatus.java          # Enum: DEPOT, IN_TRANSIT, MAINTENANCE
│   ├── Route.java
│   ├── Passenger.java
│   └── MaintenanceTask.java
├── controller/
│   ├── FleetManager.java           # Core data controller (serialized)
│   └── TripSimulator.java          # Runnable trip simulation
├── util/
│   ├── TripLog.java                # Generic log container
│   └── ReceiptWriter.java          # File I/O for receipts
└── view/
    └── MainController.java         # JavaFX UI controller

src/main/resources/com/transroute/
├── view/MainView.fxml              # UI layout
└── css/style.css                   # Styling
```

## Setup & Run

### Prerequisites
- Java 21+
- Maven 3.8+

### Run

```bash
git clone https://github.com/AnirudhhaU/transroute.git
cd transroute
mvn javafx:run
```

Or build a JAR:

```bash
mvn clean package
java -jar target/TransRoute-1.0.0.jar
```

> **Note:** `fleet_data.dat` is auto-generated in the project root on first run and persists fleet state between sessions.

## Tech Stack

Java 21 · JavaFX 21 · Maven · OOP · Multithreading · Generics · Collections · Serialization · File I/O
