package com.example.wms.domain;

import java.util.Objects;

/**
 * Represents a physical storage location.
 */
public class StorageLocation {
    private final String id;
    private final int capacity;
    private final int currentLoad;

    public StorageLocation(String id, int capacity, int currentLoad) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        if (currentLoad < 0 || currentLoad > capacity) {
            throw new IllegalArgumentException("Current load must be between 0 and capacity");
        }
        this.id = Objects.requireNonNull(id, "id");
        this.capacity = capacity;
        this.currentLoad = currentLoad;
    }

    public String getId() {
        return id;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getCurrentLoad() {
        return currentLoad;
    }

    public int getFreeCapacity() {
        return capacity - currentLoad;
    }

    public StorageLocation withLoad(int newLoad) {
        return new StorageLocation(id, capacity, newLoad);
    }
}
