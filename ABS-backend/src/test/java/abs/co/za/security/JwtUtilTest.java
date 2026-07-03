package abs.co.za.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    // Must be at least 32 chars (256 bits) for HMAC-SHA256
    private static final String SECRET      = "ThisIsATestSecretKeyForJwtTesting32";
    private static final long   EXPIRY_MS   = 3_600_000L;  // 1 hour

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() throws Exception {
        jwtUtil = new JwtUtil();

        Field secretField = JwtUtil.class.getDeclaredField("jwtSecret");
        secretField.setAccessible(true);
        secretField.set(jwtUtil, SECRET);

        Field expiryField = JwtUtil.class.getDeclaredField("expirationMs");
        expiryField.setAccessible(true);
        expiryField.set(jwtUtil, EXPIRY_MS);

        jwtUtil.afterPropertiesSet();
    }

    // ── generateToken ─────────────────────────────────────────────────────────

    @Test
    void generateToken_returnsNonNullToken() {
        // Act
        String token = jwtUtil.generateToken("user@example.com");

        // Assert
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void generateToken_tokenHasThreeParts() {
        // JWT format: header.payload.signature
        String token = jwtUtil.generateToken("user@example.com");
        assertEquals(3, token.split("\\.").length);
    }

    // ── extractUsername ────────────────────────────────────────────────────────

    @Test
    void extractUsername_returnsCorrectSubject() {
        // Arrange
        String token = jwtUtil.generateToken("user@example.com");

        // Act
        String username = jwtUtil.extractUsername(token);

        // Assert
        assertEquals("user@example.com", username);
    }

    // ── extractExpiration ──────────────────────────────────────────────────────

    @Test
    void extractExpiration_returnsDateInFuture() {
        // Arrange
        String token = jwtUtil.generateToken("user@example.com");

        // Act
        Date expiry = jwtUtil.extractExpiration(token);

        // Assert
        assertTrue(expiry.after(new Date()));
    }

    // ── isTokenExpired ────────────────────────────────────────────────────────

    @Test
    void isTokenExpired_freshToken_returnsFalse() {
        // Arrange
        String token = jwtUtil.generateToken("user@example.com");

        // Act
        boolean expired = jwtUtil.isTokenExpired(token);

        // Assert
        assertFalse(expired);
    }

    @Test
    void isTokenExpired_tokenWithNegativeExpiry_throwsExpiredJwtException() throws Exception {
        // Arrange — generate a token with -1 ms expiry (immediately expired)
        Field expiryField = JwtUtil.class.getDeclaredField("expirationMs");
        expiryField.setAccessible(true);
        expiryField.set(jwtUtil, -1L);

        String token = jwtUtil.generateToken("user@example.com");

        // Act & Assert — JJWT throws ExpiredJwtException during parsing of an expired token
        assertThrows(io.jsonwebtoken.ExpiredJwtException.class,
                () -> jwtUtil.isTokenExpired(token));
    }

    // ── validateToken ─────────────────────────────────────────────────────────

    @Test
    void validateToken_matchingUsernameAndFreshToken_returnsTrue() {
        // Arrange
        String token = jwtUtil.generateToken("user@example.com");

        // Act
        boolean valid = jwtUtil.validateToken(token, "user@example.com");

        // Assert
        assertTrue(valid);
    }

    @Test
    void validateToken_wrongUsername_returnsFalse() {
        // Arrange
        String token = jwtUtil.generateToken("user@example.com");

        // Act
        boolean valid = jwtUtil.validateToken(token, "other@example.com");

        // Assert
        assertFalse(valid);
    }

    @Test
    void validateToken_expiredToken_throwsExpiredJwtException() throws Exception {
        // Arrange — expired token
        Field expiryField = JwtUtil.class.getDeclaredField("expirationMs");
        expiryField.setAccessible(true);
        expiryField.set(jwtUtil, -1L);
        String token = jwtUtil.generateToken("user@example.com");

        // Act & Assert — JJWT throws ExpiredJwtException during parsing
        assertThrows(io.jsonwebtoken.ExpiredJwtException.class,
                () -> jwtUtil.validateToken(token, "user@example.com"));
    }
}
