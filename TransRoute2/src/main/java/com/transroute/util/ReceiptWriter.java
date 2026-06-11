package com.transroute.util;

import com.transroute.model.Passenger;
import com.transroute.model.Vehicle;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Handles all file output for the TransRoute system.
 *
 * Week 5: I/O Streams – uses BufferedWriter to write receipts and manifests.
 *         BufferedWriter buffers characters in memory before flushing to disk,
 *         reducing costly disk I/O operations.
 */
public class ReceiptWriter {

    private static final String RECEIPT_FILE  = "receipts.txt";
    private static final String MANIFEST_FILE = "manifest.txt";
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");

    // ── Individual Receipt ─────────────────────────────────────────────────

    /**
     * Appends a single trip receipt to receipts.txt.
     * Uses append=true so previous receipts are preserved.
     */
    public static void writeReceipt(Passenger passenger, Vehicle vehicle) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RECEIPT_FILE, true))) {
            String line = "=".repeat(55);
            bw.write(line); bw.newLine();
            bw.write("           TRANSROUTE TRIP RECEIPT"); bw.newLine();
            bw.write(line); bw.newLine();
            bw.write(String.format("  Receipt Date  : %s%n", LocalDateTime.now().format(FMT)));
            bw.write(String.format("  Passenger ID  : %s%n", passenger.getPassengerId()));
            bw.write(String.format("  Passenger     : %s%n", passenger.getName()));
            bw.write(String.format("  Vehicle       : %s (%s)%n",
                    vehicle.getVehicleId(), vehicle.getType()));
            bw.write(String.format("  Driver        : %s%n", vehicle.getDriverName()));
            bw.write(String.format("  From          : %s%n", passenger.getFromStation()));
            bw.write(String.format("  To            : %s%n", passenger.getToStation()));
            bw.write(String.format("  Seat Number   : %d%n", passenger.getSeatNumber()));
            bw.write("-".repeat(55)); bw.newLine();
            bw.write(String.format("  TOTAL FARE    : ₹ %.2f%n", passenger.getFare()));
            bw.write(line); bw.newLine();
            bw.newLine();
        }
    }

    // ── Passenger Manifest ─────────────────────────────────────────────────

    /**
     * Writes the full passenger manifest for a vehicle to manifest.txt.
     */
    public static void writeManifest(Vehicle vehicle, List<Passenger> passengers) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(MANIFEST_FILE, true))) {
            String line = "=".repeat(65);
            bw.write(line); bw.newLine();
            bw.write(String.format("  MANIFEST – %s | %s | Driver: %s%n",
                    vehicle.getVehicleId(), vehicle.getType(), vehicle.getDriverName()));
            bw.write(String.format("  Generated : %s%n", LocalDateTime.now().format(FMT)));
            bw.write(String.format("  Route     : %s | Booked: %d / %d%n",
                    vehicle.getRouteId(), vehicle.getSeatsBooked(), vehicle.getCapacity()));
            bw.write(line); bw.newLine();
            bw.write(String.format("  %-8s %-20s %-15s %-15s %s%n",
                    "ID", "Name", "From", "To", "Fare (₹)"));
            bw.write("-".repeat(65)); bw.newLine();

            for (Passenger p : passengers) {
                bw.write(String.format("  %-8s %-20s %-15s %-15s %.2f%n",
                        p.getPassengerId(), p.getName(),
                        p.getFromStation(), p.getToStation(), p.getFare()));
            }

            bw.write(line); bw.newLine();
            bw.newLine();
        }
    }
}
