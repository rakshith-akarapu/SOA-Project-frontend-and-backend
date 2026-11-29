package com.precisionautocare.auth;

import com.precisionautocare.auth.controller.AuthController;
import com.precisionautocare.auth.dto.LoginRequest;
import com.precisionautocare.auth.dto.RegisterRequest;
import com.precisionautocare.auth.entity.User;
import com.precisionautocare.auth.repository.UserRepository;
import com.precisionautocare.common.security.JwtAuthenticationFilter;
import com.precisionautocare.common.security.JwtPrincipal;
import com.precisionautocare.common.security.JwtService;
import com.precisionautocare.common.security.UserRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthSecurityTests {
    private static final String SECRET = "test-signing-secret-must-be-at-least-thirty-two-bytes";

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void publicRegistrationAlwaysPersistsCustomerRole() {
        UserRepository users = mock(UserRepository.class);
        PasswordEncoder passwords = mock(PasswordEncoder.class);
        when(users.findByUsername("new-user")).thenReturn(Optional.empty());
        when(passwords.encode("password123")).thenReturn("encoded");
        when(users.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = new AuthController(users, passwords, new JwtService(SECRET))
                .register(new RegisterRequest("new-user", "password123"));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertEquals(UserRole.CUSTOMER.name(), saved.getValue().getRole());
        assertEquals("encoded", saved.getValue().getPassword());
    }

    @Test
    void filterMapsSignedRoleAndRejectsInvalidToken() throws Exception {
        JwtService jwt = new JwtService(SECRET);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwt);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + jwt.generateToken(42L, "tech", UserRole.TECHNICIAN));
        filter.doFilter(request, new MockHttpServletResponse(), (req, res) -> {});

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertTrue(auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TECHNICIAN")));
        assertEquals(42L, ((JwtPrincipal) auth.getPrincipal()).userId());

        SecurityContextHolder.clearContext();
        request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid.token.value");
        filter.doFilter(request, new MockHttpServletResponse(), (req, res) -> {});
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
