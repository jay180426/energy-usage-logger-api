package io.github.jay180426.energylogger.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDeviceRequest(

        @NotBlank(message = "name is required")
        @Size(max = 100, message = "name must be at most 100 characters")
        String name,

        @NotBlank(message = "type is required")
        @Size(max = 50, message = "type must be at most 50 characters")
        String type
) {
}
