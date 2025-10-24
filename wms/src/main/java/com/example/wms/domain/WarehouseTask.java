package com.example.wms.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * A task to be executed inside the warehouse, e.g. a pick task.
 */
public class WarehouseTask {
    public enum Type { PICK, PUTAWAY, CYCLE_COUNT }
    public enum Status { CREATED, RELEASED, COMPLETED }

    private final String taskId;
    private final Type type;
    private final String referenceId;
    private final Instant createdAt;
    private final Status status;

    public WarehouseTask(String taskId, Type type, String referenceId, Instant createdAt, Status status) {
        this.taskId = Objects.requireNonNull(taskId, "taskId");
        this.type = Objects.requireNonNull(type, "type");
        this.referenceId = Objects.requireNonNull(referenceId, "referenceId");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.status = Objects.requireNonNull(status, "status");
    }

    public String getTaskId() {
        return taskId;
    }

    public Type getType() {
        return type;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Status getStatus() {
        return status;
    }

    public WarehouseTask withStatus(Status newStatus) {
        return new WarehouseTask(taskId, type, referenceId, createdAt, newStatus);
    }
}
