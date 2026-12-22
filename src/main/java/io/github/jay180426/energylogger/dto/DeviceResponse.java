package io.github.jay180426.energylogger.dto;

import io.github.jay180426.energylogger.model.Device;

public record DeviceResponse(Long id, String name, String type) {

    public static DeviceResponse from(Device device) {
        return new DeviceResponse(device.getId(), device.getName(), device.getType());
    }
}
