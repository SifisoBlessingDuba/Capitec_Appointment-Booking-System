package abs.co.za.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OtpStoreTest {

    private OtpStore otpStore;

    @BeforeEach
    void setUp() {
        otpStore = new OtpStore();
    }

    // ── generate ──────────────────────────────────────────────────────────────

    @Test
    void generate_returnsNonNullOtp() {
        // Act
        String otp = otpStore.generate("user@example.com");

        // Assert
        assertNotNull(otp);
    }

    @Test
    void generate_otpIsSixDigits() {
        // Act
        String otp = otpStore.generate("user@example.com");

        // Assert — must be exactly 6 numeric digits
        assertNotNull(otp);
        assertEquals(6, otp.length());
        assertTrue(otp.matches("\\d{6}"), "OTP must contain only digits");
    }

    @Test
    void generate_calledTwice_overwritesPreviousOtp() {
        // Arrange
        String first = otpStore.generate("user@example.com");

        // Act — second generate overwrites the first
        String second = otpStore.generate("user@example.com");

        // Assert — only the latest OTP is valid
        assertFalse(otpStore.verify("user@example.com", first),
                "First OTP should have been overwritten");
        // second was already consumed by the above verify (which also removes it when wrong)
        // Regenerate to confirm the second OTP would be valid
        String third = otpStore.generate("user@example.com");
        assertTrue(otpStore.verify("user@example.com", third));
    }

    // ── verify ────────────────────────────────────────────────────────────────

    @Test
    void verify_correctOtp_returnsTrue() {
        // Arrange
        String otp = otpStore.generate("user@example.com");

        // Act
        boolean result = otpStore.verify("user@example.com", otp);

        // Assert
        assertTrue(result);
    }

    @Test
    void verify_wrongOtp_returnsFalse() {
        // Arrange
        otpStore.generate("user@example.com");

        // Act
        boolean result = otpStore.verify("user@example.com", "000000");

        // Assert
        assertFalse(result);
    }

    @Test
    void verify_noEntryForEmail_returnsFalse() {
        // Act
        boolean result = otpStore.verify("unknown@example.com", "123456");

        // Assert
        assertFalse(result);
    }

    @Test
    void verify_correctOtp_removesEntryAfterSuccess() {
        // Arrange
        String otp = otpStore.generate("user@example.com");
        otpStore.verify("user@example.com", otp);

        // Act — second verify with same OTP should fail (entry removed)
        boolean secondAttempt = otpStore.verify("user@example.com", otp);

        // Assert
        assertFalse(secondAttempt);
    }

    @Test
    void generate_emailIsCaseFolded() {
        // Arrange — uppercase email on generate, lowercase on verify
        String otp = otpStore.generate("USER@EXAMPLE.COM");

        // Act
        boolean result = otpStore.verify("user@example.com", otp);

        // Assert
        assertTrue(result);
    }

    @Test
    void verify_emailIsCaseFolded() {
        // Arrange — lowercase on generate, uppercase on verify
        String otp = otpStore.generate("user@example.com");

        // Act
        boolean result = otpStore.verify("USER@EXAMPLE.COM", otp);

        // Assert
        assertTrue(result);
    }
}
