package com.example.wms.service;

import com.example.wms.domain.CustomerOrder;
import com.example.wms.domain.InventoryItem;
import com.example.wms.domain.StorageLocation;
import com.example.wms.domain.WarehouseTask;
import com.example.wms.exception.InsufficientInventoryException;
import com.example.wms.exception.InventoryException;
import com.example.wms.exception.LocationCapacityExceededException;
import com.example.wms.repository.InventoryRepository;
import com.example.wms.repository.WarehouseTaskRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Core WMS service that coordinates inventory and task creation.
 */
public class WarehouseManagementService {

    private final InventoryRepository inventoryRepository;
    private final WarehouseTaskRepository taskRepository;
    private final Map<String, StorageLocation> locations = new ConcurrentHashMap<>();

    public WarehouseManagementService(InventoryRepository inventoryRepository,
                                       WarehouseTaskRepository taskRepository) {
        this.inventoryRepository = inventoryRepository;
        this.taskRepository = taskRepository;
    }

    public void registerLocation(StorageLocation location) {
        locations.put(location.getId(), location);
    }

    public StorageLocation getLocation(String locationId) {
        StorageLocation location = locations.get(locationId);
        if (location == null) {
            throw new InventoryException("Unknown location: " + locationId);
        }
        return location;
    }

    public InventoryItem receiveInventory(String itemId, String itemName, String locationId, int quantity) {
        StorageLocation location = getLocation(locationId);
        StorageLocation updated = adjustLocationLoad(location, quantity);
        locations.put(locationId, updated);

        Optional<InventoryItem> existing = inventoryRepository.findById(itemId);
        InventoryItem updatedItem = existing
                .map(item -> item.withQuantity(item.getQuantity() + quantity))
                .orElseGet(() -> new InventoryItem(itemId, itemName, locationId, quantity));
        inventoryRepository.save(updatedItem);
        return updatedItem;
    }

    public InventoryItem moveInventory(String itemId, String targetLocationId) {
        InventoryItem item = inventoryRepository.findById(itemId)
                .orElseThrow(() -> new InventoryException("Item not found: " + itemId));
        StorageLocation currentLocation = getLocation(item.getLocationId());
        StorageLocation targetLocation = getLocation(targetLocationId);

        StorageLocation freed = adjustLocationLoad(currentLocation, -item.getQuantity());
        StorageLocation occupied = adjustLocationLoad(targetLocation, item.getQuantity());
        locations.put(currentLocation.getId(), freed);
        locations.put(targetLocation.getId(), occupied);

        InventoryItem relocated = item.relocate(targetLocationId);
        inventoryRepository.save(relocated);
        return relocated;
    }

    public List<WarehouseTask> planOutboundOrder(CustomerOrder order) {
        List<WarehouseTask> tasks = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : order.getRequestedItems().entrySet()) {
            String itemId = entry.getKey();
            int requiredQuantity = entry.getValue();
            InventoryItem inventoryItem = inventoryRepository.findById(itemId)
                    .orElseThrow(() -> new InsufficientInventoryException("Item not found: " + itemId));
            if (inventoryItem.getQuantity() < requiredQuantity) {
                throw new InsufficientInventoryException("Insufficient quantity for item " + itemId);
            }

            InventoryItem updated = inventoryItem.withQuantity(inventoryItem.getQuantity() - requiredQuantity);
            inventoryRepository.save(updated);
            StorageLocation location = getLocation(inventoryItem.getLocationId());
            locations.put(location.getId(), adjustLocationLoad(location, -requiredQuantity));

            WarehouseTask task = new WarehouseTask(
                    UUID.randomUUID().toString(),
                    WarehouseTask.Type.PICK,
                    order.getOrderId(),
                    Instant.now(),
                    WarehouseTask.Status.CREATED
            );
            taskRepository.save(task);
            tasks.add(task);
        }
        return tasks;
    }

    public WarehouseTask releaseTask(String taskId) {
        WarehouseTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new InventoryException("Task not found: " + taskId));
        WarehouseTask updated = task.withStatus(WarehouseTask.Status.RELEASED);
        taskRepository.save(updated);
        return updated;
    }

    public WarehouseTask completeTask(String taskId) {
        WarehouseTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new InventoryException("Task not found: " + taskId));
        WarehouseTask updated = task.withStatus(WarehouseTask.Status.COMPLETED);
        taskRepository.save(updated);
        return updated;
    }

    public List<WarehouseTask> getAllTasks() {
        return taskRepository.findAll();
    }

    private StorageLocation adjustLocationLoad(StorageLocation location, int delta) {
        int newLoad = location.getCurrentLoad() + delta;
        if (newLoad < 0) {
            throw new InventoryException("Location load cannot be negative");
        }
        if (newLoad > location.getCapacity()) {
            throw new LocationCapacityExceededException("Location capacity exceeded for " + location.getId());
        }
        return location.withLoad(newLoad);
    }
}
