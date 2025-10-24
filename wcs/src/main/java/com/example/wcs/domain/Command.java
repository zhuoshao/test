package com.example.wcs.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * Command sent to a device.
 */
public class Command {
    private final String id;
    private final String deviceId;
    private final String payload;
    private final Instant createdAt;

    public Command(String id, String deviceId, String payload, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.deviceId = Objects.requireNonNull(deviceId, "deviceId");
        this.payload = Objects.requireNonNull(payload, "payload");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    public String getId() {
        return id;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
