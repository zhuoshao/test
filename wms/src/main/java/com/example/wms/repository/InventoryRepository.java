package com.example.wms.repository;

import com.example.wms.domain.InventoryItem;

import java.util.List;
import java.util.Optional;

/**
 * Repository abstraction for inventory data.
 */
public interface InventoryRepository {
    Optional<InventoryItem> findById(String itemId);

    List<InventoryItem> findByLocation(String locationId);

    void save(InventoryItem item);
}
