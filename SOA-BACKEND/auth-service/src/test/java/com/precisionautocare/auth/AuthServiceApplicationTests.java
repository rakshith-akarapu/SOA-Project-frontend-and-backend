package com.precisionautocare.auth;

import com.precisionautocare.common.security.JwtService;
import com.precisionautocare.common.security.UserRole;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AuthServiceApplicationTests {
    private static final String SECRET = "test-signing-secret-must-be-at-least-thirty-two-bytes";

    @Test
    void tokenCarriesTrustedRoleAndParserValidatesIt() {
        JwtService jwt = new JwtService(SECRET);
        String token = jwt.generateToken("tech-user", UserRole.TECHNICIAN);
        assertTrue(jwt.isTokenValid(token));
        assertEquals("tech-user", jwt.extractUsername(token));
        assertEquals(UserRole.TECHNICIAN, jwt.extractRole(token));
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        JwtService issuer = new JwtService(SECRET);
        JwtService verifier = new JwtService("another-test-signing-secret-at-least-thirty-two-bytes");
        assertFalse(verifier.isTokenValid(issuer.generateToken("admin", UserRole.ADMIN)));
    }

    @Test
    void legacyClientRoleUsesCustomerPermissions() {
        assertEquals(UserRole.CUSTOMER, UserRole.from("client"));
    }
}
