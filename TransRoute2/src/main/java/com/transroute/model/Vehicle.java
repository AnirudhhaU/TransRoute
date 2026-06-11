package com.transroute.model;

import java.io.Serializable;

/**
 * Abstract base class for all transit vehicles.
 * Week 1: OOP – Inheritance & Polymorphism
 */
public abstract class Vehicle implements Serializable {

    private static final long serialVersionUID = 1L;

    private String vehicleId;
    private String driverName;
    private String routeId;
    private VehicleStatus status;
    private int capacity;
    private int seatsBooked;

    public Vehicle(String vehicleId, int capacity) {
        this.vehicleId  = vehicleId;
        this.capacity   = capacity;
        this.seatsBooked = 0;
        this.status     = VehicleStatus.DEPOT;
        this.driverName = "Unassigned";
        this.routeId    = "None";
    }

    // ── Abstract methods – overridden per vehicle type (Polymorphism) ──────

    /** Returns the vehicle type label shown in the UI. */
    public abstract String getType();

    /** Consumption rate per km (fuel litres or kWh). */
    public abstract double getConsumptionRate();

    /** Calculates trip cost for a given distance in km. */
    public abstract double calculateFare(double distanceKm);

    // ── Concrete shared behaviour ──────────────────────────────────────────

    public boolean bookSeat() {
        if (seatsBooked < capacity) {
            seatsBooked++;
            return true;
        }
        return false;
    }

    public boolean cancelSeat() {
        if (seatsBooked > 0) {
            seatsBooked--;
            return true;
        }
        return false;
    }

    public int getAvailableSeats() {
        return capacity - seatsBooked;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────

    public String getVehicleId()               { return vehicleId; }
    public String getDriverName()              { return driverName; }
    public String getRouteId()                 { return routeId; }
    public VehicleStatus getStatus()           { return status; }
    public int getCapacity()                   { return capacity; }
    public int getSeatsBooked()                { return seatsBooked; }

    public void setDriverName(String name)     { this.driverName = name; }
    public void setRouteId(String routeId)     { this.routeId = routeId; }
    public void setStatus(VehicleStatus s)     { this.status = s; }
    public void setSeatsBooked(int n)          { this.seatsBooked = n; }

    @Override
    public String toString() {
        return String.format("[%s] %s | Driver: %s | Route: %s | Status: %s | Seats: %d/%d",
                getType(), vehicleId, driverName, routeId, status, seatsBooked, capacity);
    }
}
