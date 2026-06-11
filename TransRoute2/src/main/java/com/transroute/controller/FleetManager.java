package com.transroute.controller;

import com.transroute.model.*;
import com.transroute.util.TripLog;

import java.io.*;
import java.util.*;

/**
 * Central controller managing all transit data.
 *
 * Week 4: Synchronization  – synchronized methods prevent double-booking
 * Week 6: Serialization    – save/load to fleet_data.dat
 * Week 8: Collections      – ArrayList<Vehicle>, HashMap<String, Route>
 */
public class FleetManager implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String DATA_FILE = "fleet_data.dat";

    // Week 8 – ArrayList for the active fleet
    private ArrayList<Vehicle> fleet;

    // Week 8 – HashMap for O(1) Route ID → Route lookup
    private HashMap<String, Route> routeMap;

    // Week 7 – Generics: separate typed logs
    private TripLog<Passenger>       passengerLog;
    private TripLog<MaintenanceTask> maintenanceLog;

    private int passengerIdCounter = 1;
    private int taskIdCounter      = 1;

    // ── Singleton-style factory ────────────────────────────────────────────

    public FleetManager() {
        fleet          = new ArrayList<>();
        routeMap       = new HashMap<>();
        passengerLog   = new TripLog<>("Passenger Log");
        maintenanceLog = new TripLog<>("Maintenance Log");
        seedDefaultData();
    }

    // ── Fleet Operations ───────────────────────────────────────────────────

    public void addVehicle(Vehicle v) {
        fleet.add(v);
    }

    public boolean removeVehicle(String vehicleId) {
        return fleet.removeIf(v -> v.getVehicleId().equals(vehicleId));
    }

    /** Returns an unmodifiable live snapshot of the fleet list. */
    public List<Vehicle> getFleet() {
        return Collections.unmodifiableList(fleet);
    }

    public Optional<Vehicle> findVehicle(String vehicleId) {
        return fleet.stream()
                    .filter(v -> v.getVehicleId().equals(vehicleId))
                    .findFirst();
    }

    // ── Route Operations ───────────────────────────────────────────────────

    public void addRoute(Route r) {
        routeMap.put(r.getRouteId(), r);
    }

    /** O(1) lookup – Week 8 HashMap benefit. */
    public Route getRoute(String routeId) {
        return routeMap.get(routeId);
    }

    public Collection<Route> getAllRoutes() {
        return routeMap.values();
    }

    // ── Booking (synchronized – Week 4) ───────────────────────────────────

    /**
     * Books a seat on the given vehicle for a passenger.
     * synchronized prevents two admins from double-booking the same seat.
     */
    public synchronized Passenger bookPassenger(String vehicleId, String name,
                                                String from, String to) {
        Optional<Vehicle> opt = findVehicle(vehicleId);
        if (opt.isEmpty()) return null;

        Vehicle v = opt.get();
        if (!v.bookSeat()) return null;   // No available seat

        Route route = routeMap.values().stream()
                .filter(r -> r.getOrigin().equalsIgnoreCase(from)
                          && r.getDestination().equalsIgnoreCase(to))
                .findFirst()
                .orElse(null);

        double distKm = (route != null) ? route.getDistanceKm() : 50.0;
        double fare   = v.calculateFare(distKm);
        int    seat   = v.getSeatsBooked();

        String pid = String.format("P%04d", passengerIdCounter++);
        Passenger p = new Passenger(pid, name, vehicleId, from, to, fare, seat);
        passengerLog.addEntry(p);
        return p;
    }

    /**
     * Cancels a passenger booking.
     * synchronized to stay consistent with bookPassenger.
     */
    public synchronized boolean cancelBooking(String passengerId) {
        List<Passenger> entries = new ArrayList<>(passengerLog.getEntries());
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).getPassengerId().equals(passengerId)) {
                findVehicle(entries.get(i).getVehicleId())
                        .ifPresent(Vehicle::cancelSeat);
                passengerLog.removeEntry(i);
                return true;
            }
        }
        return false;
    }

    // ── Maintenance ────────────────────────────────────────────────────────

    public synchronized MaintenanceTask scheduleMaintenanceTask(
            String vehicleId, String description, java.time.LocalDate date) {
        Optional<Vehicle> opt = findVehicle(vehicleId);
        if (opt.isEmpty()) return null;
        opt.get().setStatus(VehicleStatus.MAINTENANCE);
        String tid = String.format("T%04d", taskIdCounter++);
        MaintenanceTask task = new MaintenanceTask(tid, vehicleId, description, date);
        maintenanceLog.addEntry(task);
        return task;
    }

    // ── Vehicle Status ─────────────────────────────────────────────────────

    public void assignRouteAndDriver(String vehicleId, String routeId, String driver) {
        findVehicle(vehicleId).ifPresent(v -> {
            v.setRouteId(routeId);
            v.setDriverName(driver);
        });
    }

    public void setVehicleStatus(String vehicleId, VehicleStatus status) {
        findVehicle(vehicleId).ifPresent(v -> v.setStatus(status));
    }

    // ── Logs ───────────────────────────────────────────────────────────────

    public TripLog<Passenger>       getPassengerLog()   { return passengerLog; }
    public TripLog<MaintenanceTask> getMaintenanceLog() { return maintenanceLog; }

    // ── Serialization (Week 6) ─────────────────────────────────────────────

    /** Saves the entire FleetManager state to fleet_data.dat. */
    public void saveToFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(DATA_FILE))) {
            oos.writeObject(this);
        }
    }

    /** Loads FleetManager state from fleet_data.dat, or returns a fresh one. */
    public static FleetManager loadFromFile() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return new FleetManager();
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(f))) {
            return (FleetManager) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Could not load saved data; starting fresh. " + e.getMessage());
            return new FleetManager();
        }
    }

    // ── Seed Data ──────────────────────────────────────────────────────────

    private void seedDefaultData() {
        // Vehicles
        fleet.add(new IntercityBus("BUS-001", 45));
        fleet.add(new IntercityBus("BUS-002", 45));
        fleet.add(new CityShuttle("SHT-001", 20));
        fleet.add(new CityShuttle("SHT-002", 20));
        fleet.add(new MetroTrain("TRN-001", 200));

        // Routes
        addRoute(new Route("R01", "Mangalore",  "Udupi",       58.0, 90));
        addRoute(new Route("R02", "Udupi",      "Kundapura",   75.0, 110));
        addRoute(new Route("R03", "Mangalore",  "Hubli",       220.0, 300));
        addRoute(new Route("R04", "Udupi",      "Bangalore",   410.0, 480));
        addRoute(new Route("R05", "Kundapura",  "Mangalore",   90.0, 130));
    }
}
