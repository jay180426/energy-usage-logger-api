package io.github.jay180426.energylogger.dto;

import io.github.jay180426.energylogger.repository.DeviceUsageRow;
import java.math.BigDecimal;

public record DeviceUsageResponse(
        Long deviceId, String deviceName, String deviceType, BigDecimal totalKwh, long readingCount) {

    public static DeviceUsageResponse from(DeviceUsageRow row) {
        return new DeviceUsageResponse(
                row.getDeviceId(), row.getDeviceName(), row.getDeviceType(),
                row.getTotalKwh(), row.getReadingCount());
    }
}
