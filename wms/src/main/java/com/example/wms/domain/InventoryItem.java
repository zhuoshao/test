package com.example.wms.domain;

import java.util.Objects;

/**
 * Represents a quantity of a specific SKU stored in the warehouse.
 */
public class InventoryItem {
    private final String itemId;
    private final String name;
    private final String locationId;
    private final int quantity;

    public InventoryItem(String itemId, String name, String locationId, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        this.itemId = Objects.requireNonNull(itemId, "itemId");
        this.name = Objects.requireNonNull(name, "name");
        this.locationId = Objects.requireNonNull(locationId, "locationId");
        this.quantity = quantity;
    }

    public String getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public String getLocationId() {
        return locationId;
    }

    public int getQuantity() {
        return quantity;
    }

    public InventoryItem relocate(String newLocationId) {
        return new InventoryItem(itemId, name, newLocationId, quantity);
    }

    public InventoryItem withQuantity(int newQuantity) {
        return new InventoryItem(itemId, name, locationId, newQuantity);
    }
}
