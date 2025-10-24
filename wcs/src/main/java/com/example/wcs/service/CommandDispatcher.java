package com.example.wcs.service;

import com.example.wcs.device.DeviceRegistry;
import com.example.wcs.domain.Command;
import com.example.wcs.domain.Device;
import com.example.wcs.telemetry.DeviceTelemetry;
import com.example.wcs.telemetry.TelemetryCollector;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * High level dispatcher that sends commands to devices and records telemetry.
 */
public class CommandDispatcher {

    private final DeviceRegistry deviceRegistry;
    private final TelemetryCollector telemetryCollector;

    public CommandDispatcher(DeviceRegistry deviceRegistry, TelemetryCollector telemetryCollector) {
        this.deviceRegistry = deviceRegistry;
        this.telemetryCollector = telemetryCollector;
    }

    public Command sendCommand(String deviceId, String payload) {
        Optional<Device> device = deviceRegistry.findById(deviceId);
        if (device.isEmpty()) {
            throw new IllegalArgumentException("Device not found: " + deviceId);
        }

        Command command = new Command(UUID.randomUUID().toString(), deviceId, payload, Instant.now());
        Device updatedDevice = device.get().withStatus(Device.Status.RUNNING);
        deviceRegistry.update(updatedDevice);

        telemetryCollector.record(new DeviceTelemetry(deviceId, Instant.now(), "Command sent: " + payload));
        return command;
    }

    public void acknowledgeCompletion(String deviceId) {
        Device device = deviceRegistry.findById(deviceId)
                .orElseThrow(() -> new IllegalArgumentException("Device not found: " + deviceId));
        deviceRegistry.update(device.withStatus(Device.Status.IDLE));
        telemetryCollector.record(new DeviceTelemetry(deviceId, Instant.now(), "Command completed"));
    }
}
