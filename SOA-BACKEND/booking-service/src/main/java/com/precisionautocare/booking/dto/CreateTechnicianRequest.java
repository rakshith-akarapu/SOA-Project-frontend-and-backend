package com.precisionautocare.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateTechnicianRequest(
        @NotBlank(message = "Technician name is required")
        String name,
        @NotBlank(message = "Specialization is required")
        String specialization,
        @NotNull(message = "Service center ID is required")
        @Positive(message = "Service center ID must be positive")
        Long serviceCenterId,
        Boolean available) {
}
