package com.precisionautocare.servicecenter.dto;

import jakarta.validation.constraints.NotBlank;

public record ServiceCenterRequest(
        @NotBlank(message = "Center name is required")
        String name,
        @NotBlank(message = "City is required")
        String city,
        @NotBlank(message = "Address is required")
        String address,
        Boolean active) {
}
