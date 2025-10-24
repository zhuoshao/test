package com.example.wcs.device;

import com.example.wcs.domain.Device;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stores registered devices and their current state.
 */
public class DeviceRegistry {

    private final Map<String, Device> devices = new ConcurrentHashMap<>();

    public void register(Device device) {
        devices.put(device.getId(), device);
    }

    public Optional<Device> findById(String deviceId) {
        return Optional.ofNullable(devices.get(deviceId));
    }

    public void update(Device device) {
        devices.put(device.getId(), device);
    }

    public Collection<Device> list() {
        return devices.values();
    }
}
