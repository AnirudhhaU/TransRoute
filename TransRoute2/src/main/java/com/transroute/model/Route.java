package com.transroute.model;

import java.io.Serializable;

/**
 * Represents a transit route between two stations.
 * Week 8: Stored in HashMap<String, Route> for O(1) lookup by routeId
 */
public class Route implements Serializable {

    private static final long serialVersionUID = 1L;

    private String routeId;
    private String origin;
    private String destination;
    private double distanceKm;
    private int    estimatedMinutes;

    public Route(String routeId, String origin, String destination,
                 double distanceKm, int estimatedMinutes) {
        this.routeId           = routeId;
        this.origin            = origin;
        this.destination       = destination;
        this.distanceKm        = distanceKm;
        this.estimatedMinutes  = estimatedMinutes;
    }

    public String getRouteId()          { return routeId; }
    public String getOrigin()           { return origin; }
    public String getDestination()      { return destination; }
    public double getDistanceKm()       { return distanceKm; }
    public int    getEstimatedMinutes() { return estimatedMinutes; }

    public String getDisplayName() {
        return routeId + ": " + origin + " → " + destination;
    }

    @Override
    public String toString() {
        return String.format("Route[%s] %s → %s | %.1f km | ~%d min",
                routeId, origin, destination, distanceKm, estimatedMinutes);
    }
}
