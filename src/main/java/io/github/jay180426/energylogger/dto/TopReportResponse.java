package io.github.jay180426.energylogger.dto;

import java.time.LocalDate;
import java.util.List;

public record TopReportResponse(int days, LocalDate from, LocalDate to, List<DeviceUsageResponse> devices) {
}
