package com.precisionautocare.record.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateServiceRecordRequest(
        @NotNull(message = "Service date is required")
        LocalDate serviceDate,
        @NotBlank(message = "Service details are required")
        String serviceDetails,
        @NotBlank(message = "Technician name is required")
        String technicianName) {
}
