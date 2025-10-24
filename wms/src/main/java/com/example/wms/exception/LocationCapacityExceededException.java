package com.example.wms.exception;

/**
 * Thrown when trying to load more inventory than a location can hold.
 */
public class LocationCapacityExceededException extends InventoryException {
    public LocationCapacityExceededException(String message) {
        super(message);
    }
}
