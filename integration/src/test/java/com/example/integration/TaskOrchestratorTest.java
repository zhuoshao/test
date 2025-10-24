package com.example.integration;

import com.example.wcs.device.DeviceRegistry;
import com.example.wcs.domain.Device;
import com.example.wcs.service.CommandDispatcher;
import com.example.wcs.telemetry.TelemetryCollector;
import com.example.wms.domain.CustomerOrder;
import com.example.wms.domain.StorageLocation;
import com.example.wms.repository.InMemoryInventoryRepository;
import com.example.wms.repository.InMemoryWarehouseTaskRepository;
import com.example.wms.service.WarehouseManagementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TaskOrchestratorTest {

    private WarehouseManagementService wmsService;
    private TaskOrchestrator orchestrator;
    private DeviceRegistry deviceRegistry;

    @BeforeEach
    void setUp() {
        wmsService = new WarehouseManagementService(new InMemoryInventoryRepository(), new InMemoryWarehouseTaskRepository());
        wmsService.registerLocation(new StorageLocation("A1", 100, 0));
        wmsService.receiveInventory("SKU-1", "Battery Cell", "A1", 30);

        deviceRegistry = new DeviceRegistry();
        deviceRegistry.register(new Device("DEV-1", Device.Type.SHUTTLE, Device.Status.IDLE));
        CommandDispatcher dispatcher = new CommandDispatcher(deviceRegistry, new TelemetryCollector());

        orchestrator = new TaskOrchestrator(wmsService, dispatcher);
        orchestrator.registerDefaultDevice(com.example.wms.domain.WarehouseTask.Type.PICK, "DEV-1");
    }

    @Test
    void processOrderCreatesCommandsAndUpdatesTasks() {
        CustomerOrder order = new CustomerOrder("ORDER-1", Map.of("SKU-1", 5), Instant.now());
        List<String> dispatchedTaskIds = orchestrator.processOrder(order);
        assertEquals(1, dispatchedTaskIds.size());
        assertEquals(com.example.wms.domain.WarehouseTask.Status.RELEASED,
                wmsService.getAllTasks().get(0).getStatus());
        assertEquals(Device.Status.RUNNING, deviceRegistry.findById("DEV-1").orElseThrow().getStatus());
    }

    @Test
    void missingDeviceConfigurationFailsFast() {
        orchestrator = new TaskOrchestrator(wmsService, new CommandDispatcher(deviceRegistry, new TelemetryCollector()));
        CustomerOrder order = new CustomerOrder("ORDER-1", Map.of("SKU-1", 5), Instant.now());
        assertThrows(IllegalStateException.class, () -> orchestrator.processOrder(order));
    }
}
