package com.transroute.util;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Generic type-safe log container.
 * Week 7: Generics – stores either Passenger objects or MaintenanceTask objects.
 *
 * Usage:
 *   TripLog<Passenger>        passengerLog = new TripLog<>("Passenger Log");
 *   TripLog<MaintenanceTask>  maintLog     = new TripLog<>("Maintenance Log");
 */
public class TripLog<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String     logName;
    private final List<T>    entries;

    public TripLog(String logName) {
        this.logName = logName;
        this.entries = new ArrayList<>();
    }

    /** Adds an entry to the log. */
    public void addEntry(T entry) {
        entries.add(entry);
    }

    /** Removes an entry by index. */
    public boolean removeEntry(int index) {
        if (index >= 0 && index < entries.size()) {
            entries.remove(index);
            return true;
        }
        return false;
    }

    /** Returns an unmodifiable view of all entries. */
    public List<T> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public int size()    { return entries.size(); }
    public boolean isEmpty() { return entries.isEmpty(); }
    public String getLogName() { return logName; }

    /** Clears all entries. */
    public void clear() { entries.clear(); }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("=== " + logName + " ===\n");
        for (int i = 0; i < entries.size(); i++) {
            sb.append(String.format("%2d. %s%n", i + 1, entries.get(i)));
        }
        if (entries.isEmpty()) sb.append("  (empty)\n");
        return sb.toString();
    }
}
