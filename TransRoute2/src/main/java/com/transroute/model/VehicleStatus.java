package com.transroute.model;

/**
 * Represents the operational status of a transit vehicle.
 * Week 2: Enums & Wrapper Types
 */
public enum VehicleStatus {
    DEPOT       ("Depot",       "#26C6A6"),   // Green
    TRANSIT     ("In-Transit",  "#00B8FF"),   // Blue
    MAINTENANCE ("Maintenance", "#EF5350");   // Red

    private final String label;
    private final String hexColor;

    VehicleStatus(String label, String hexColor) {
        this.label    = label;
        this.hexColor = hexColor;
    }

    public String getLabel()    { return label; }
    public String getHexColor() { return hexColor; }

    @Override
    public String toString() { return label; }
}
