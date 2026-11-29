package com.precisionautocare.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record CreateBookingRequest(
        @Positive(message = "User ID must be positive")
        Long userId,
        @NotNull(message = "Vehicle ID is required")
        @Positive(message = "Vehicle ID must be positive")
        Long vehicleId,
        @NotNull(message = "Service date is required")
        LocalDate serviceDate,
        @NotBlank(message = "Service type is required")
        String serviceType,
        @NotNull(message = "Service center ID is required")
        @Positive(message = "Service center ID must be positive")
        Long serviceCenterId) {
}
