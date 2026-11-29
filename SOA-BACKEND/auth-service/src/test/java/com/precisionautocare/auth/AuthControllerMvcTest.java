package com.precisionautocare.auth;

import com.precisionautocare.auth.config.SecurityConfig;
import com.precisionautocare.auth.controller.AuthController;
import com.precisionautocare.auth.entity.User;
import com.precisionautocare.auth.repository.UserRepository;
import com.precisionautocare.common.CommonSecurityAutoConfiguration;
import com.precisionautocare.common.security.JwtService;
import com.precisionautocare.common.security.UserRole;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, CommonSecurityAutoConfiguration.class})
@TestPropertySource(properties = {
        "security.jwt.secret=test-signing-secret-must-be-at-least-thirty-two-bytes"
})
class AuthControllerMvcTest {

    private static final String SECRET = "test-signing-secret-must-be-at-least-thirty-two-bytes";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void registerCreatesCustomerAndRejectsInvalidOrDuplicate() throws Exception {
        when(userRepository.findByUsername("alice")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"alice","password":"password123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("alice"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));

        // Invalid short password -> 400
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ab","password":"123"}
                                """))
                .andExpect(status().isBadRequest());

        // Duplicate username -> 409
        when(userRepository.findByUsername("alice"))
                .thenReturn(Optional.of(new User("alice", "hashed", "CUSTOMER")));
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"alice","password":"password123"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void loginReturnsJwtOnValidCredentialsAnd401OnBadCredentials() throws Exception {
        PasswordEncoder encoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        User stored = new User("bob", encoder.encode("secret123"), "ADMIN");
        when(userRepository.findByUsername("bob")).thenReturn(Optional.of(stored));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"bob","password":"secret123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.username").value("bob"))
                .andExpect(jsonPath("$.role").value("ADMIN"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"bob","password":"wrong"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meEndpointRequiresValidNonExpiredToken() throws Exception {
        // Missing token -> 401
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());

        // Invalid token -> 401
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());

        // Expired token -> 401
        String expired = Jwts.builder()
                .subject("alice")
                .claim("role", "CUSTOMER")
                .issuedAt(new Date(System.currentTimeMillis() - 7_200_000L))
                .expiration(new Date(System.currentTimeMillis() - 3_600_000L))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + expired))
                .andExpect(status().isUnauthorized());

        // Valid token -> 200
        String valid = jwtService.generateToken(7L, "alice", UserRole.CUSTOMER);
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + valid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.username").value("alice"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));
    }

    @Test
    void openApiConfigIncludesBearerSecurityAndDocsEndpointIsPermitted() throws Exception {
        var openApi = new com.precisionautocare.common.config.OpenApiConfig().precisionAutoOpenAPI("auth-service");
        var scheme = openApi.getComponents().getSecuritySchemes().get("bearerAuth");
        org.junit.jupiter.api.Assertions.assertNotNull(scheme);
        org.junit.jupiter.api.Assertions.assertEquals("bearer", scheme.getScheme());
        org.junit.jupiter.api.Assertions.assertEquals("JWT", scheme.getBearerFormat());

        // SecurityConfig permits /v3/api-docs without a JWT (returns 404 in sliced @WebMvcTest without springdoc auto-config, not 401/403)
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isNotFound());
    }
}
