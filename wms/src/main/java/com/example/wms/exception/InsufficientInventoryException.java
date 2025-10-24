package com.example.wms.exception;

/**
 * Thrown when inventory is insufficient to fulfill a request.
 */
public class InsufficientInventoryException extends InventoryException {
    public InsufficientInventoryException(String message) {
        super(message);
    }
}
