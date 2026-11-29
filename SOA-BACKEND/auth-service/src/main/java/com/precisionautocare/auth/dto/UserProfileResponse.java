package com.precisionautocare.auth.dto;

public record UserProfileResponse(
        Long id,
        String username,
        String role) {
}
