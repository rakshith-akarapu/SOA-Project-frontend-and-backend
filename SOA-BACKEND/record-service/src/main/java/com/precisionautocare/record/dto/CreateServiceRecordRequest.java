package com.precisionautocare.record.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record CreateServiceRecordRequest(
        Long userId,
        @NotNull(message = "Vehicle ID is required")
        @Positive(message = "Vehicle ID must be positive")
        Long vehicleId,
        @NotNull(message = "Booking ID is required")
        @Positive(message = "Booking ID must be positive")
        Long bookingId,
        @NotNull(message = "Service date is required")
        LocalDate serviceDate,
        @NotBlank(message = "Service details are required")
        String serviceDetails,
        @NotBlank(message = "Technician name is required")
        String technicianName) {
}
