package com.example.wms.domain;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * Represents an outbound order that needs to be fulfilled.
 */
public class CustomerOrder {
    private final String orderId;
    private final Map<String, Integer> requestedItems;
    private final Instant createdAt;

    public CustomerOrder(String orderId, Map<String, Integer> requestedItems, Instant createdAt) {
        this.orderId = Objects.requireNonNull(orderId, "orderId");
        this.requestedItems = Map.copyOf(requestedItems);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    public String getOrderId() {
        return orderId;
    }

    public Map<String, Integer> getRequestedItems() {
        return Collections.unmodifiableMap(requestedItems);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
