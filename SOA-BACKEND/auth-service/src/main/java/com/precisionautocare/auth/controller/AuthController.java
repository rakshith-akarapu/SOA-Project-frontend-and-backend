package com.precisionautocare.auth.controller;

import com.precisionautocare.auth.dto.AuthResponse;
import com.precisionautocare.auth.dto.LoginRequest;
import com.precisionautocare.auth.dto.RegisterRequest;
import com.precisionautocare.auth.dto.UserProfileResponse;
import com.precisionautocare.auth.entity.User;
import com.precisionautocare.auth.repository.UserRepository;
import com.precisionautocare.common.exception.ConflictException;
import com.precisionautocare.common.security.JwtPrincipal;
import com.precisionautocare.common.security.JwtService;
import com.precisionautocare.common.security.UserRole;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserProfileResponse> register(@Valid @RequestBody RegisterRequest request) {
        String normalizedUsername = request.username().trim();
        if (userRepository.findByUsername(normalizedUsername).isPresent()) {
            throw new ConflictException("Username already exists");
        }

        User saved = userRepository.save(new User(
                normalizedUsername,
                passwordEncoder.encode(request.password()),
                UserRole.CUSTOMER.name()
        ));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UserProfileResponse(saved.getId(), saved.getUsername(), saved.getRole()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        User existingUser = userRepository
                .findByUsername(request.username().trim())
                .orElse(null);

        if (existingUser == null || !passwordEncoder.matches(request.password(), existingUser.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
        }

        UserRole role;
        try {
            role = UserRole.from(existingUser.getRole());
        } catch (IllegalArgumentException invalidRole) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Account role is not valid");
        }

        String token = jwtService.generateToken(existingUser.getId(), existingUser.getUsername(), role);
        return ResponseEntity.ok(new AuthResponse(token, existingUser.getId(), existingUser.getUsername(), role.name()));
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> me(@AuthenticationPrincipal JwtPrincipal principal) {
        return ResponseEntity.ok(new UserProfileResponse(
                principal.userId(),
                principal.username(),
                principal.role().name()
        ));
    }
}
