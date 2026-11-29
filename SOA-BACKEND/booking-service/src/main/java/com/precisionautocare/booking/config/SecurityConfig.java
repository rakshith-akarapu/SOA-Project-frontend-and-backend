package com.precisionautocare.booking.config;

import com.precisionautocare.common.security.JwtAuthenticationFilter;
import com.precisionautocare.common.security.SecurityResponseHandlers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/api/bookings/**").hasAnyRole("ADMIN", "TECHNICIAN", "CUSTOMER")
                .requestMatchers(HttpMethod.GET, "/api/technicians/**").hasAnyRole("ADMIN", "TECHNICIAN", "CUSTOMER")
                .requestMatchers("/api/technicians/**").hasAnyRole("ADMIN", "TECHNICIAN")
                .anyRequest().authenticated()
            )
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(SecurityResponseHandlers.unauthorizedEntryPoint())
                .accessDeniedHandler(SecurityResponseHandlers.accessDeniedHandler())
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
