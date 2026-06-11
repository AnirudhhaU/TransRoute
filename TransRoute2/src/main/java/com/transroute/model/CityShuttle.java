package com.transroute.model;

/**
 * Electric city shuttle for short urban routes.
 * Week 1: Inheritance – extends Vehicle
 */
public class CityShuttle extends Vehicle {

    private static final long serialVersionUID = 1L;

    /** kWh consumed per km. */
    private static final double ENERGY_RATE_PER_KM = 0.18;
    private static final double FARE_PER_KM = 1.20;

    public CityShuttle(String vehicleId, int capacity) {
        super(vehicleId, capacity);
    }

    @Override
    public String getType() { return "City Shuttle"; }

    @Override
    public double getConsumptionRate() { return ENERGY_RATE_PER_KM; }

    @Override
    public double calculateFare(double distanceKm) {
        return 15.0 + (distanceKm * FARE_PER_KM);
    }
}
