package com.example.wms.repository;

import com.example.wms.domain.InventoryItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread safe in-memory inventory repository for demos and testing.
 */
public class InMemoryInventoryRepository implements InventoryRepository {

    private final Map<String, InventoryItem> items = new ConcurrentHashMap<>();

    @Override
    public Optional<InventoryItem> findById(String itemId) {
        return Optional.ofNullable(items.get(itemId));
    }

    @Override
    public List<InventoryItem> findByLocation(String locationId) {
        List<InventoryItem> result = new ArrayList<>();
        for (InventoryItem item : items.values()) {
            if (item.getLocationId().equals(locationId)) {
                result.add(item);
            }
        }
        return result;
    }

    @Override
    public void save(InventoryItem item) {
        items.put(item.getItemId(), item);
    }
}
