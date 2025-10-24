package com.example.wcs.telemetry;

import java.time.Instant;
import java.util.Objects;

/**
 * Telemetry emitted from a device.
 */
public class DeviceTelemetry {
    private final String deviceId;
    private final Instant timestamp;
    private final String message;

    public DeviceTelemetry(String deviceId, Instant timestamp, String message) {
        this.deviceId = Objects.requireNonNull(deviceId, "deviceId");
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
        this.message = Objects.requireNonNull(message, "message");
    }

    public String getDeviceId() {
        return deviceId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getMessage() {
        return message;
    }
}
