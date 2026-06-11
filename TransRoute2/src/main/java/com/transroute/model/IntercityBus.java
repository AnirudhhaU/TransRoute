package com.transroute.model;

/**
 * Diesel-powered intercity bus.
 * Week 1: Inheritance – extends Vehicle
 */
public class IntercityBus extends Vehicle {

    private static final long serialVersionUID = 1L;

    /** Litres of diesel consumed per km. */
    private static final double DIESEL_RATE_PER_KM = 0.35;
    /** Base fare per km in rupees. */
    private static final double FARE_PER_KM = 1.80;

    public IntercityBus(String vehicleId, int capacity) {
        super(vehicleId, capacity);
    }

    @Override
    public String getType() { return "Intercity Bus"; }

    @Override
    public double getConsumptionRate() { return DIESEL_RATE_PER_KM; }

    @Override
    public double calculateFare(double distanceKm) {
        // Base fare + per-km charge
        return 30.0 + (distanceKm * FARE_PER_KM);
    }
}
