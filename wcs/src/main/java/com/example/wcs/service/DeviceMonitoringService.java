package com.example.wcs.service;

import com.example.wcs.device.DeviceRegistry;
import com.example.wcs.domain.Device;

import java.util.Collection;

/**
 * Provides read access to device state.
 */
public class DeviceMonitoringService {

    private final DeviceRegistry registry;

    public DeviceMonitoringService(DeviceRegistry registry) {
        this.registry = registry;
    }

    public Collection<Device> listDevices() {
        return registry.list();
    }
}
