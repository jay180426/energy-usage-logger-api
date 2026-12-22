package io.github.jay180426.energylogger.repository;

import java.math.BigDecimal;

/** One row of a usage report, filled from a native SQL query by matching column aliases. */
public interface DeviceUsageRow {

    Long getDeviceId();

    String getDeviceName();

    String getDeviceType();

    BigDecimal getTotalKwh();

    Long getReadingCount();
}
