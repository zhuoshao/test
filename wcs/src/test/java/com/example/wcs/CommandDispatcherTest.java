package com.example.wcs;

import com.example.wcs.device.DeviceRegistry;
import com.example.wcs.domain.Device;
import com.example.wcs.service.CommandDispatcher;
import com.example.wcs.telemetry.TelemetryCollector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandDispatcherTest {

    private DeviceRegistry registry;
    private TelemetryCollector telemetryCollector;
    private CommandDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        registry = new DeviceRegistry();
        telemetryCollector = new TelemetryCollector();
        dispatcher = new CommandDispatcher(registry, telemetryCollector);
        registry.register(new Device("DEV-1", Device.Type.SHUTTLE, Device.Status.IDLE));
    }

    @Test
    void sendingCommandUpdatesDeviceStatus() {
        dispatcher.sendCommand("DEV-1", "MOVE_TO_AISLE");
        Device device = registry.findById("DEV-1").orElseThrow();
        assertEquals(Device.Status.RUNNING, device.getStatus());
        assertEquals(1, telemetryCollector.snapshot().size());
    }

    @Test
    void acknowledgeCompletionReturnsDeviceToIdle() {
        dispatcher.sendCommand("DEV-1", "MOVE_TO_AISLE");
        dispatcher.acknowledgeCompletion("DEV-1");
        Device device = registry.findById("DEV-1").orElseThrow();
        assertEquals(Device.Status.IDLE, device.getStatus());
        assertEquals(2, telemetryCollector.snapshot().size());
    }

    @Test
    void sendingCommandToUnknownDeviceFails() {
        assertThrows(IllegalArgumentException.class, () -> dispatcher.sendCommand("UNKNOWN", "TEST"));
    }
}
