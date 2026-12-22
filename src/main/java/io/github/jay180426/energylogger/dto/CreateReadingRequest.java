package io.github.jay180426.energylogger.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;

public record CreateReadingRequest(

        @NotNull(message = "deviceId is required")
        @Positive(message = "deviceId must be a positive number")
        Long deviceId,

        @NotNull(message = "kwh is required")
        @Positive(message = "kwh must be greater than 0")
        @Digits(integer = 9, fraction = 3,
                message = "kwh must have at most 9 digits before and 3 after the decimal point")
        BigDecimal kwh,

        @NotNull(message = "recordedAt is required")
        @PastOrPresent(message = "recordedAt must not be in the future")
        Instant recordedAt
) {
}
