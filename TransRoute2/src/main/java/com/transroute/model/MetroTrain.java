package com.transroute.model;

/**
 * High-capacity metro/rail train.
 * Week 1: Inheritance – extends Vehicle
 */
public class MetroTrain extends Vehicle {

    private static final long serialVersionUID = 1L;

    /** kWh per km (rail is more efficient per passenger). */
    private static final double ENERGY_RATE_PER_KM = 0.10;
    private static final double FARE_PER_KM = 2.50;

    public MetroTrain(String vehicleId, int capacity) {
        super(vehicleId, capacity);
    }

    @Override
    public String getType() { return "Metro Train"; }

    @Override
    public double getConsumptionRate() { return ENERGY_RATE_PER_KM; }

    @Override
    public double calculateFare(double distanceKm) {
        return 20.0 + (distanceKm * FARE_PER_KM);
    }
}
