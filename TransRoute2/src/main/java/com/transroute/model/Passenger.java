package com.transroute.model;

import java.io.Serializable;

/**
 * Represents a booked passenger on a trip.
 * Week 6: Serializable for fleet_data.dat persistence
 */
public class Passenger implements Serializable {

    private static final long serialVersionUID = 1L;

    private String passengerId;
    private String name;
    private String vehicleId;
    private String fromStation;
    private String toStation;
    private double fare;
    private int seatNumber;

    public Passenger(String passengerId, String name, String vehicleId,
                     String fromStation, String toStation, double fare, int seatNumber) {
        this.passengerId  = passengerId;
        this.name         = name;
        this.vehicleId    = vehicleId;
        this.fromStation  = fromStation;
        this.toStation    = toStation;
        this.fare         = fare;
        this.seatNumber   = seatNumber;
    }

    // Getters
    public String getPassengerId()  { return passengerId; }
    public String getName()         { return name; }
    public String getVehicleId()    { return vehicleId; }
    public String getFromStation()  { return fromStation; }
    public String getToStation()    { return toStation; }
    public double getFare()         { return fare; }
    public int    getSeatNumber()   { return seatNumber; }

    @Override
    public String toString() {
        return String.format("Passenger[%s] %s | %s → %s | Seat %d | ₹%.2f",
                passengerId, name, fromStation, toStation, seatNumber, fare);
    }
}
