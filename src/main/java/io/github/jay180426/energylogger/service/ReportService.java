package io.github.jay180426.energylogger.service;

import io.github.jay180426.energylogger.dto.DailyReportResponse;
import io.github.jay180426.energylogger.dto.DeviceUsageResponse;
import io.github.jay180426.energylogger.dto.TopReportResponse;
import io.github.jay180426.energylogger.exception.InvalidReportParameterException;
import io.github.jay180426.energylogger.repository.ReadingRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    static final int MAX_DAYS = 366;

    private final ReadingRepository readingRepository;

    public ReportService(ReadingRepository readingRepository) {
        this.readingRepository = readingRepository;
    }

    @Transactional(readOnly = true)
    public DailyReportResponse daily(LocalDate date) {
        Instant start = startOfUtcDay(date);
        Instant end = startOfUtcDay(date.plusDays(1));

        List<DeviceUsageResponse> devices = readingRepository.totalsPerDevice(start, end).stream()
                .map(DeviceUsageResponse::from)
                .toList();

        BigDecimal total = devices.stream()
                .map(DeviceUsageResponse::totalKwh)
                .reduce(new BigDecimal("0.000"), BigDecimal::add);

        return new DailyReportResponse(date, total, devices);
    }

    @Transactional(readOnly = true)
    public TopReportResponse top(int days) {
        if (days < 1 || days > MAX_DAYS) {
            throw new InvalidReportParameterException("'days' must be between 1 and " + MAX_DAYS);
        }

        // "Last N days" = today (UTC) plus the N-1 full days before it.
        LocalDate to = LocalDate.now(ZoneOffset.UTC);
        LocalDate from = to.minusDays(days - 1L);

        List<DeviceUsageResponse> devices = readingRepository
                .topDevices(startOfUtcDay(from), startOfUtcDay(to.plusDays(1))).stream()
                .map(DeviceUsageResponse::from)
                .toList();

        return new TopReportResponse(days, from, to, devices);
    }

    private static Instant startOfUtcDay(LocalDate date) {
        return date.atStartOfDay(ZoneOffset.UTC).toInstant();
    }
}
