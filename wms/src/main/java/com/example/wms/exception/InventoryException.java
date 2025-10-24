package com.example.wms.exception;

/**
 * Base exception type for inventory related failures.
 */
public class InventoryException extends RuntimeException {
    public InventoryException(String message) {
        super(message);
    }
}
