package com.yumigo.security;

import com.yumigo.config.JwtProperties;
import com.yumigo.entity.User;
import com.yumigo.enums.Role;
import com.yumigo.enums.UserStatus;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-with-at-least-32-characters-long";

    private JwtService serviceWith(long expiryMinutes, String secret) {
        return new JwtService(new JwtProperties(secret, expiryMinutes, 7, "yumigo"));
    }

    private CustomUserDetails customer() {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", 42L);     // id has no setter, so set it directly
        user.setEmail("test@example.com");
        user.setPasswordHash("hash");
        user.setRole(Role.CUSTOMER);
        user.setStatus(UserStatus.ACTIVE);
        return new CustomUserDetails(user);
    }

    @Test
    void valid_token_is_accepted_and_returns_the_user_id() {
        JwtService jwt = serviceWith(15, SECRET);
        String token = jwt.generateAccessToken(customer());

        assertTrue(jwt.isValid(token));
        assertEquals(42L, jwt.extractUserId(token));
    }

    @Test
    void expired_token_is_rejected() {
        JwtService jwt = serviceWith(-1, SECRET);          // already expired when created
        String token = jwt.generateAccessToken(customer());

        assertFalse(jwt.isValid(token));
    }

    @Test
    void tampered_token_is_rejected() {
        JwtService jwt = serviceWith(15, SECRET);
        String token = jwt.generateAccessToken(customer());

        int i = token.indexOf('.') + 5;                    // a character inside the payload
        char changed = token.charAt(i) == 'a' ? 'b' : 'a';
        String tampered = token.substring(0, i) + changed + token.substring(i + 1);

        assertFalse(jwt.isValid(tampered));
    }

    @Test
    void token_signed_with_another_secret_is_rejected() {
        String token = serviceWith(15, "another-secret-key-with-at-least-32-chars!!").generateAccessToken(customer());

        assertFalse(serviceWith(15, SECRET).isValid(token));
    }
}