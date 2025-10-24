package com.example.wcs.domain;

import java.util.Objects;

/**
 * Represents a material handling device managed by the WCS.
 */
public class Device {
    public enum Type { SHUTTLE, CONVEYOR, LIFT }
    public enum Status { IDLE, RUNNING, ERROR }

    private final String id;
    private final Type type;
    private final Status status;

    public Device(String id, Type type, Status status) {
        this.id = Objects.requireNonNull(id, "id");
        this.type = Objects.requireNonNull(type, "type");
        this.status = Objects.requireNonNull(status, "status");
    }

    public String getId() {
        return id;
    }

    public Type getType() {
        return type;
    }

    public Status getStatus() {
        return status;
    }

    public Device withStatus(Status newStatus) {
        return new Device(id, type, newStatus);
    }
}
