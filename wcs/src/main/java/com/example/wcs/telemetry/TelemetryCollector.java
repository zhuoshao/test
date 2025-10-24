package com.example.wcs.telemetry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Collects telemetry messages for later inspection.
 */
public class TelemetryCollector {

    private final List<DeviceTelemetry> events = new ArrayList<>();

    public synchronized void record(DeviceTelemetry telemetry) {
        events.add(telemetry);
    }

    public synchronized List<DeviceTelemetry> snapshot() {
        return Collections.unmodifiableList(new ArrayList<>(events));
    }
}
