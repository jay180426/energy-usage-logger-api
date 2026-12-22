package io.github.jay180426.energylogger.dto;

import io.github.jay180426.energylogger.model.Reading;
import java.math.BigDecimal;
import java.time.Instant;

public record ReadingResponse(Long id, Long deviceId, BigDecimal kwh, Instant recordedAt) {

    public static ReadingResponse from(Reading reading) {
        return new ReadingResponse(
                reading.getId(),
                reading.getDevice().getId(),
                reading.getKwh(),
                reading.getRecordedAt());
    }
}
