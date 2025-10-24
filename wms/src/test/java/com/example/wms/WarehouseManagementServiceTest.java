package com.example.wms;

import com.example.wms.domain.CustomerOrder;
import com.example.wms.domain.InventoryItem;
import com.example.wms.domain.StorageLocation;
import com.example.wms.domain.WarehouseTask;
import com.example.wms.exception.InsufficientInventoryException;
import com.example.wms.exception.LocationCapacityExceededException;
import com.example.wms.repository.InMemoryInventoryRepository;
import com.example.wms.repository.InMemoryWarehouseTaskRepository;
import com.example.wms.service.WarehouseManagementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class WarehouseManagementServiceTest {

    private WarehouseManagementService service;

    @BeforeEach
    void setUp() {
        service = new WarehouseManagementService(new InMemoryInventoryRepository(), new InMemoryWarehouseTaskRepository());
        service.registerLocation(new StorageLocation("A1", 100, 0));
        service.registerLocation(new StorageLocation("B1", 50, 0));
    }

    @Test
    void receiveInventoryIncreasesLocationLoad() {
        InventoryItem item = service.receiveInventory("SKU-1", "Battery Cell", "A1", 10);
        assertEquals(10, item.getQuantity());
        assertEquals("A1", item.getLocationId());
    }

    @Test
    void receivingBeyondCapacityThrowsException() {
        assertThrows(LocationCapacityExceededException.class,
                () -> service.receiveInventory("SKU-1", "Battery Cell", "B1", 60));
    }

    @Test
    void planOutboundOrderCreatesTasksAndUpdatesInventory() {
        service.receiveInventory("SKU-1", "Battery Cell", "A1", 20);
        CustomerOrder order = new CustomerOrder("ORDER-1", Map.of("SKU-1", 5), Instant.now());

        List<WarehouseTask> tasks = service.planOutboundOrder(order);
        assertEquals(1, tasks.size());
        WarehouseTask task = tasks.get(0);
        assertEquals(WarehouseTask.Type.PICK, task.getType());
        assertEquals(WarehouseTask.Status.CREATED, task.getStatus());

        InventoryItem remaining = service.receiveInventory("SKU-1", "Battery Cell", "A1", 0);
        assertEquals(15, remaining.getQuantity());
    }

    @Test
    void planOutboundOrderFailsWhenInventoryIsInsufficient() {
        service.receiveInventory("SKU-1", "Battery Cell", "A1", 2);
        CustomerOrder order = new CustomerOrder("ORDER-1", Map.of("SKU-1", 5), Instant.now());
        assertThrows(InsufficientInventoryException.class, () -> service.planOutboundOrder(order));
    }

    @Test
    void tasksCanBeReleasedAndCompleted() {
        service.receiveInventory("SKU-1", "Battery Cell", "A1", 20);
        WarehouseTask task = service.planOutboundOrder(new CustomerOrder("ORDER-1", Map.of("SKU-1", 5), Instant.now()))
                .get(0);

        WarehouseTask released = service.releaseTask(task.getTaskId());
        assertEquals(WarehouseTask.Status.RELEASED, released.getStatus());

        WarehouseTask completed = service.completeTask(task.getTaskId());
        assertEquals(WarehouseTask.Status.COMPLETED, completed.getStatus());
    }
}
