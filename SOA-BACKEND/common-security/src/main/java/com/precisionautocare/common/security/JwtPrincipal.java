package com.precisionautocare.common.security;

public record JwtPrincipal(Long userId, String username, UserRole role) {

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public boolean isTechnician() {
        return role == UserRole.TECHNICIAN;
    }

    public boolean isCustomer() {
        return role == UserRole.CUSTOMER;
    }
}
