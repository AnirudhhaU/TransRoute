package com.transroute.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a scheduled maintenance task for a vehicle.
 * Week 7: Used as the generic type parameter T in TripLog<MaintenanceTask>
 */
public class MaintenanceTask implements Serializable {

    private static final long serialVersionUID = 1L;

    private String taskId;
    private String vehicleId;
    private String description;
    private LocalDate scheduledDate;
    private boolean completed;

    public MaintenanceTask(String taskId, String vehicleId, String description, LocalDate scheduledDate) {
        this.taskId        = taskId;
        this.vehicleId     = vehicleId;
        this.description   = description;
        this.scheduledDate = scheduledDate;
        this.completed     = false;
    }

    public String    getTaskId()        { return taskId; }
    public String    getVehicleId()     { return vehicleId; }
    public String    getDescription()   { return description; }
    public LocalDate getScheduledDate() { return scheduledDate; }
    public boolean   isCompleted()      { return completed; }
    public void      setCompleted(boolean completed) { this.completed = completed; }

    @Override
    public String toString() {
        return String.format("Task[%s] Vehicle:%s | %s | %s | %s",
                taskId, vehicleId, description, scheduledDate,
                completed ? "✓ Done" : "Pending");
    }
}
