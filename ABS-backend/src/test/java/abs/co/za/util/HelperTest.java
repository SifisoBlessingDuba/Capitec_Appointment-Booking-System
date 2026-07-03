package abs.co.za.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HelperTest {

    // ── isNullOrEmpty ──────────────────────────────────────────────────────────

    @Test
    void isNullOrEmpty_nullInput_returnsTrue() {
        // Arrange
        String input = null;

        // Act & Assert
        assertTrue(Helper.isNullOrEmpty(input));
    }

    @Test
    void isNullOrEmpty_emptyString_returnsTrue() {
        // Arrange
        String input = "";

        // Act & Assert
        assertTrue(Helper.isNullOrEmpty(input));
    }

    @Test
    void isNullOrEmpty_whitespaceOnly_returnsTrue() {
        // Arrange
        String input = "   ";

        // Act & Assert
        assertTrue(Helper.isNullOrEmpty(input));
    }

    @Test
    void isNullOrEmpty_validString_returnsFalse() {
        // Arrange
        String input = "hello";

        // Act & Assert
        assertFalse(Helper.isNullOrEmpty(input));
    }

    // ── isValidEmail ──────────────────────────────────────────────────────────

    @Test
    void isValidEmail_validEmail_returnsTrue() {
        assertTrue(Helper.isValidEmail("user@example.com"));
    }

    @Test
    void isValidEmail_withSubdomain_returnsTrue() {
        assertTrue(Helper.isValidEmail("user@mail.example.co.za"));
    }

    @Test
    void isValidEmail_missingAtSign_returnsFalse() {
        assertFalse(Helper.isValidEmail("userexample.com"));
    }

    @Test
    void isValidEmail_missingDomain_returnsFalse() {
        assertFalse(Helper.isValidEmail("user@"));
    }

    @Test
    void isValidEmail_nullEmail_returnsFalse() {
        assertFalse(Helper.isValidEmail(null));
    }

    // ── isValidPhone ──────────────────────────────────────────────────────────

    @Test
    void isValidPhone_validPhone_returnsTrue() {
        // Arrange — SA mobile number starting with 0 followed by 9 digits
        String phone = "0821234567";

        // Act & Assert
        assertTrue(Helper.isValidPhone(phone));
    }

    @Test
    void isValidPhone_doesNotStartWithZero_returnsFalse() {
        assertFalse(Helper.isValidPhone("1234567890"));
    }

    @Test
    void isValidPhone_tooShort_returnsFalse() {
        assertFalse(Helper.isValidPhone("012345678"));
    }

    @Test
    void isValidPhone_tooLong_returnsFalse() {
        assertFalse(Helper.isValidPhone("01234567890"));
    }

    @Test
    void isValidPhone_null_returnsFalse() {
        assertFalse(Helper.isValidPhone(null));
    }

    @Test
    void isValidPhone_containsLetters_returnsFalse() {
        assertFalse(Helper.isValidPhone("082abc4567"));
    }

    // ── isValidIdNumber ────────────────────────────────────────────────────────

    @Test
    void isValidIdNumber_validId_returnsTrue() {
        // Arrange — YYMMDD + 4 digits + [01] + 2 digits = 13 chars
        String id = "9001015009087";

        // Act & Assert
        assertTrue(Helper.isValidIdNumber(id));
    }

    @Test
    void isValidIdNumber_invalidMonth_returnsFalse() {
        // Month 13 is invalid
        assertFalse(Helper.isValidIdNumber("9013015009087"));
    }

    @Test
    void isValidIdNumber_invalidDay_returnsFalse() {
        // Day 00 is invalid
        assertFalse(Helper.isValidIdNumber("9001005009087"));
    }

    @Test
    void isValidIdNumber_invalidCitizenDigit_returnsFalse() {
        // Citizen digit must be 0 or 1; 5 is invalid
        assertFalse(Helper.isValidIdNumber("9001015009587"));
    }

    @Test
    void isValidIdNumber_tooShort_returnsFalse() {
        assertFalse(Helper.isValidIdNumber("900101500908"));
    }

    @Test
    void isValidIdNumber_null_returnsFalse() {
        assertFalse(Helper.isValidIdNumber(null));
    }

    // ── isValidPassword ────────────────────────────────────────────────────────

    @Test
    void isValidPassword_validPassword_returnsTrue() {
        // Arrange — uppercase, lowercase, digit, special char, 6+ chars
        assertTrue(Helper.isValidPassword("Test@123"));
    }

    @Test
    void isValidPassword_noUppercase_returnsFalse() {
        assertFalse(Helper.isValidPassword("test@123"));
    }

    @Test
    void isValidPassword_noLowercase_returnsFalse() {
        assertFalse(Helper.isValidPassword("TEST@123"));
    }

    @Test
    void isValidPassword_noDigit_returnsFalse() {
        assertFalse(Helper.isValidPassword("Test@abc"));
    }

    @Test
    void isValidPassword_noSpecialChar_returnsFalse() {
        assertFalse(Helper.isValidPassword("Test1234"));
    }

    @Test
    void isValidPassword_tooShort_returnsFalse() {
        assertFalse(Helper.isValidPassword("T@1a"));
    }

    @Test
    void isValidPassword_null_returnsFalse() {
        assertFalse(Helper.isValidPassword(null));
    }

    // ── isValidBoolean ────────────────────────────────────────────────────────

    @Test
    void isValidBoolean_trueValue_returnsTrue() {
        assertTrue(Helper.isValidBoolean(Boolean.TRUE));
    }

    @Test
    void isValidBoolean_falseValue_returnsTrue() {
        assertTrue(Helper.isValidBoolean(Boolean.FALSE));
    }

    @Test
    void isValidBoolean_nullValue_returnsFalse() {
        assertFalse(Helper.isValidBoolean(null));
    }

    // ── isAnyValidDate ────────────────────────────────────────────────────────

    @Test
    void isAnyValidDate_nonNullDate_returnsTrue() {
        assertTrue(Helper.isAnyValidDate(LocalDateTime.now()));
    }

    @Test
    void isAnyValidDate_null_returnsFalse() {
        assertFalse(Helper.isAnyValidDate(null));
    }

    // ── isFutureOrPresent ─────────────────────────────────────────────────────

    @Test
    void isFutureOrPresent_futureDate_returnsTrue() {
        // Arrange
        LocalDateTime future = LocalDateTime.now().plusDays(1);

        // Act & Assert
        assertTrue(Helper.isFutureOrPresent(future));
    }

    @Test
    void isFutureOrPresent_pastDate_returnsFalse() {
        // Arrange
        LocalDateTime past = LocalDateTime.now().minusDays(1);

        // Act & Assert
        assertFalse(Helper.isFutureOrPresent(past));
    }

    @Test
    void isFutureOrPresent_null_returnsFalse() {
        assertFalse(Helper.isFutureOrPresent(null));
    }

    // ── isValidStringList ─────────────────────────────────────────────────────

    @Test
    void isValidStringList_validList_returnsTrue() {
        // Arrange
        List<String> list = List.of("alpha", "beta");

        // Act & Assert
        assertTrue(Helper.isValidStringList(list));
    }

    @Test
    void isValidStringList_nullList_returnsFalse() {
        assertFalse(Helper.isValidStringList(null));
    }

    @Test
    void isValidStringList_emptyList_returnsFalse() {
        assertFalse(Helper.isValidStringList(List.of()));
    }

    @Test
    void isValidStringList_listContainingEmptyString_returnsFalse() {
        // Arrange
        List<String> list = List.of("alpha", "");

        // Act & Assert
        assertFalse(Helper.isValidStringList(list));
    }

    @Test
    void isValidStringList_listContainingBlankString_returnsFalse() {
        // Arrange
        List<String> list = List.of("alpha", "   ");

        // Act & Assert
        assertFalse(Helper.isValidStringList(list));
    }
}
