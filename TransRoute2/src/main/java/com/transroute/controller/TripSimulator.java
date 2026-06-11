package com.transroute.controller;

import com.transroute.model.Vehicle;
import com.transroute.model.VehicleStatus;
import javafx.application.Platform;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Label;

/**
 * Simulates a vehicle trip in a background thread.
 *
 * Week 3: Multithreading – implements Runnable so the UI stays responsive.
 * The ProgressBar and Label are updated on the JavaFX Application Thread
 * via Platform.runLater() to avoid threading errors.
 */
public class TripSimulator implements Runnable {

    private final Vehicle     vehicle;
    private final int         durationSeconds;   // Simulated trip duration
    private final ProgressBar progressBar;
    private final Label       statusLabel;
    private final Runnable    onComplete;
    private final FleetManager fleetManager;

    /**
     * @param vehicle         The vehicle making the trip
     * @param durationSeconds How long to simulate (e.g. 10 seconds for demo)
     * @param progressBar     JavaFX ProgressBar to update in real time
     * @param statusLabel     Label showing current trip status text
     * @param onComplete      Callback executed on the FX thread when done
     * @param fleetManager    Reference to update vehicle status
     */
    public TripSimulator(Vehicle vehicle, int durationSeconds,
                         ProgressBar progressBar, Label statusLabel,
                         Runnable onComplete, FleetManager fleetManager) {
        this.vehicle         = vehicle;
        this.durationSeconds = durationSeconds;
        this.progressBar     = progressBar;
        this.statusLabel     = statusLabel;
        this.onComplete      = onComplete;
        this.fleetManager    = fleetManager;
    }

    @Override
    public void run() {
        // Mark vehicle as IN-TRANSIT on the FX thread
        Platform.runLater(() -> {
            vehicle.setStatus(VehicleStatus.TRANSIT);
            statusLabel.setText("🚌  " + vehicle.getVehicleId() + " is en route...");
        });

        int totalSteps = durationSeconds * 10;   // Update every 100 ms
        for (int step = 0; step <= totalSteps; step++) {
            final double progress = (double) step / totalSteps;

            // Push UI updates to JavaFX Application Thread
            Platform.runLater(() -> {
                progressBar.setProgress(progress);

                int pct = (int)(progress * 100);
                if      (pct < 25)  statusLabel.setText("🚌  Departing... " + pct + "%");
                else if (pct < 50)  statusLabel.setText("🛣️  En route... " + pct + "%");
                else if (pct < 75)  statusLabel.setText("🔃  Approaching destination... " + pct + "%");
                else if (pct < 100) statusLabel.setText("📍  Almost there... " + pct + "%");
                else                statusLabel.setText("✅  Arrived!");
            });

            try {
                Thread.sleep(100);  // 100 ms pause between steps
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                Platform.runLater(() -> statusLabel.setText("⚠️  Trip interrupted."));
                return;
            }
        }

        // Trip complete – update status and call back
        Platform.runLater(() -> {
            vehicle.setStatus(VehicleStatus.DEPOT);
            progressBar.setProgress(1.0);
            if (onComplete != null) onComplete.run();
        });
    }

    /** Convenience factory – starts the simulation on a daemon thread. */
    public static Thread startTrip(Vehicle vehicle, int durationSeconds,
                                   ProgressBar bar, Label label,
                                   Runnable onComplete, FleetManager fm) {
        TripSimulator sim = new TripSimulator(vehicle, durationSeconds, bar, label, onComplete, fm);
        Thread t = new Thread(sim, "TripSim-" + vehicle.getVehicleId());
        t.setDaemon(true);   // Don't block JVM shutdown
        t.start();
        return t;
    }
}
