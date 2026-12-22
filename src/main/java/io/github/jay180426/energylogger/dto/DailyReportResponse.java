package io.github.jay180426.energylogger.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DailyReportResponse(LocalDate date, BigDecimal totalKwh, List<DeviceUsageResponse> devices) {
}
