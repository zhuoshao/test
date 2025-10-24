package com.example.integration;

import com.example.wcs.service.CommandDispatcher;
import com.example.wms.domain.CustomerOrder;
import com.example.wms.domain.WarehouseTask;
import com.example.wms.service.WarehouseManagementService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Coordinates WMS task planning with WCS device execution.
 */
public class TaskOrchestrator {

    private final WarehouseManagementService wmsService;
    private final CommandDispatcher commandDispatcher;
    private final Map<WarehouseTask.Type, String> deviceRouting = new HashMap<>();

    public TaskOrchestrator(WarehouseManagementService wmsService, CommandDispatcher commandDispatcher) {
        this.wmsService = wmsService;
        this.commandDispatcher = commandDispatcher;
    }

    public void registerDefaultDevice(WarehouseTask.Type type, String deviceId) {
        deviceRouting.put(type, deviceId);
    }

    public List<String> processOrder(CustomerOrder order) {
        List<WarehouseTask> tasks = wmsService.planOutboundOrder(order);
        List<String> dispatchedTaskIds = new ArrayList<>();
        for (WarehouseTask task : tasks) {
            String deviceId = deviceRouting.get(task.getType());
            if (deviceId == null) {
                throw new IllegalStateException("No device configured for task type " + task.getType());
            }
            commandDispatcher.sendCommand(deviceId, buildPayload(task));
            wmsService.releaseTask(task.getTaskId());
            dispatchedTaskIds.add(task.getTaskId());
        }
        return dispatchedTaskIds;
    }

    private String buildPayload(WarehouseTask task) {
        return "TASK:" + task.getTaskId() + ":" + task.getType();
    }
}
