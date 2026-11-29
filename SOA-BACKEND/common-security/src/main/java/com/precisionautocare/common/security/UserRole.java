package com.precisionautocare.common.security;

import java.util.Locale;

public enum UserRole {
    ADMIN, CUSTOMER, TECHNICIAN;

    public static UserRole from(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Role is required");
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        // Preserve legacy CLIENT accounts as CUSTOMER.
        if ("CLIENT".equals(normalized)) {
            return CUSTOMER;
        }
        return valueOf(normalized);
    }
}
