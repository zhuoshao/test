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

import java.time.Instant;
import java.util.Map;

/**
 * Demonstrates how the WMS and WCS layers collaborate.
 */
public class IntegrationApplication {

    public static void main(String[] args) {
        WarehouseManagementService wmsService = new WarehouseManagementService(
                new InMemoryInventoryRepository(), new InMemoryWarehouseTaskRepository());
        wmsService.registerLocation(new StorageLocation("A1", 100, 0));
        wmsService.receiveInventory("SKU-1", "Battery Cell", "A1", 50);

        DeviceRegistry deviceRegistry = new DeviceRegistry();
        deviceRegistry.register(new Device("DEV-1", Device.Type.SHUTTLE, Device.Status.IDLE));
        CommandDispatcher dispatcher = new CommandDispatcher(deviceRegistry, new TelemetryCollector());

        TaskOrchestrator orchestrator = new TaskOrchestrator(wmsService, dispatcher);
        orchestrator.registerDefaultDevice(com.example.wms.domain.WarehouseTask.Type.PICK, "DEV-1");

        CustomerOrder order = new CustomerOrder("ORDER-1", Map.of("SKU-1", 10), Instant.now());
        orchestrator.processOrder(order);
    }
}
