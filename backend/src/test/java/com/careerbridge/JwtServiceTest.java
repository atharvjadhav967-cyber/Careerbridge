package com.careerbridge;

import com.careerbridge.entity.Role;
import com.careerbridge.entity.User;
import com.careerbridge.security.JwtService;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private final JwtService jwt = new JwtService("test-secret-test-secret-test-secret-123", 60_000);

    private User user() {
        User u = new User();
        u.setEmail("a@b.com");
        u.setRole(Role.STUDENT);
        return u;
    }

    @Test
    void generatedTokenReturnsSameEmail() {
        assertEquals("a@b.com", jwt.extractEmail(jwt.generate(user())));
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = jwt.generate(user());
        assertThrows(JwtException.class, () -> jwt.extractEmail(token + "x"));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService expired = new JwtService("test-secret-test-secret-test-secret-123", -1000);
        assertThrows(JwtException.class, () -> jwt.extractEmail(expired.generate(user())));
    }
}
