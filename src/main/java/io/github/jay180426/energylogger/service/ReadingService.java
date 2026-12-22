package io.github.jay180426.energylogger.service;

import io.github.jay180426.energylogger.dto.CreateReadingRequest;
import io.github.jay180426.energylogger.dto.ReadingResponse;
import io.github.jay180426.energylogger.exception.DeviceNotFoundException;
import io.github.jay180426.energylogger.exception.InvalidDateRangeException;
import io.github.jay180426.energylogger.model.Device;
import io.github.jay180426.energylogger.model.Reading;
import io.github.jay180426.energylogger.repository.DeviceRepository;
import io.github.jay180426.energylogger.repository.ReadingRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReadingService {

    private final ReadingRepository readingRepository;
    private final DeviceRepository deviceRepository;

    public ReadingService(ReadingRepository readingRepository, DeviceRepository deviceRepository) {
        this.readingRepository = readingRepository;
        this.deviceRepository = deviceRepository;
    }

    @Transactional
    public ReadingResponse create(CreateReadingRequest request) {
        Device device = deviceRepository.findById(request.deviceId())
                .orElseThrow(() -> new DeviceNotFoundException(request.deviceId()));

        Reading saved = readingRepository.save(
                new Reading(device, request.kwh().setScale(3), request.recordedAt()));
        return ReadingResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ReadingResponse> findForDevice(Long deviceId, LocalDate from, LocalDate to) {
        if (!deviceRepository.existsById(deviceId)) {
            throw new DeviceNotFoundException(deviceId);
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidDateRangeException(from, to);
        }

        // Days are UTC days. 'from' is inclusive; 'to' is inclusive, so the query stops at the start of the next day.
        Instant start = (from != null)
                ? from.atStartOfDay(ZoneOffset.UTC).toInstant()
                : Instant.EPOCH;
        LocalDate lastDay = (to != null) ? to : LocalDate.now(ZoneOffset.UTC);
        Instant endExclusive = lastDay.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        return readingRepository.findForDeviceBetween(deviceId, start, endExclusive).stream()
                .map(ReadingResponse::from)
                .toList();
    }
}
