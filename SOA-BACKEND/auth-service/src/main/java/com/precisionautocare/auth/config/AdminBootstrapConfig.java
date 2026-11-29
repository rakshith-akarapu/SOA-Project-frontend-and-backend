package com.precisionautocare.auth.config;

import com.precisionautocare.auth.entity.User;
import com.precisionautocare.auth.repository.UserRepository;
import com.precisionautocare.common.security.UserRole;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrapConfig {

    @Bean
    ApplicationRunner bootstrapAdmin(
            UserRepository users,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.admin.username:}") String username,
            @Value("${app.bootstrap.admin.password:}") String password,
            @Value("${app.bootstrap.technician.username:}") String technicianUsername,
            @Value("${app.bootstrap.technician.password:}") String technicianPassword) {
        return arguments -> {
            bootstrapUser(users, passwordEncoder, username, password, UserRole.ADMIN,
                    "ADMIN_USERNAME and ADMIN_PASSWORD");
            bootstrapUser(users, passwordEncoder, technicianUsername, technicianPassword, UserRole.TECHNICIAN,
                    "TECHNICIAN_USERNAME and TECHNICIAN_PASSWORD");
        };
    }

    private void bootstrapUser(
            UserRepository users,
            PasswordEncoder passwordEncoder,
            String username,
            String password,
            UserRole role,
            String variableNames) {
        boolean usernameConfigured = !username.isBlank();
        boolean passwordConfigured = !password.isBlank();

        if (usernameConfigured != passwordConfigured) {
            throw new IllegalStateException(variableNames + " must either both be configured or both be omitted");
        }
        if (!usernameConfigured) {
            return;
        }

        users.findByUsername(username).ifPresentOrElse(existing -> {
            if (!role.name().equals(existing.getRole())) {
                existing.setRole(role.name());
                users.save(existing);
            }
        }, () -> users.save(new User(username, passwordEncoder.encode(password), role.name())));
    }
}
