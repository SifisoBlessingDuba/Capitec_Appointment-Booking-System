package abs.co.za.service;

import abs.co.za.domain.User;
import abs.co.za.dto.userDto.ResetPasswordRequestDto;
import abs.co.za.dto.userDto.UserRequestDto;
import abs.co.za.dto.userDto.UserResponseDto;
import abs.co.za.repository.IUserRepository;
import abs.co.za.util.OtpStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private static final String VALID_NATIONAL_ID = "9001015009087";
    private static final String VALID_PASSWORD    = "Test@123";
    private static final String ENCODED_PASSWORD  = "$2a$10$encodedHash";

    @Mock private IUserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private EmailService emailService;
    @Mock private OtpStore otpStore;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ── save ─────────────────────────────────────────────────────────────────

    @Test
    void save_validDto_returnsResponseDto() {
        // Arrange
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .phoneNumber("0123456789")
                .nationalID(VALID_NATIONAL_ID)
                .password(VALID_PASSWORD)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .role("USER")
                .build();
        User saved = User.builder()
                .uuid("id-1")
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .phoneNumber("0123456789")
                .nationalID(VALID_NATIONAL_ID)
                .password(ENCODED_PASSWORD)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .createdAt(LocalDateTime.now())
                .role("USER")
                .build();
        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(dto.getPhoneNumber())).thenReturn(false);
        when(userRepository.existsByNationalID(dto.getNationalID())).thenReturn(false);
        when(passwordEncoder.encode(VALID_PASSWORD)).thenReturn(ENCODED_PASSWORD);
        when(userRepository.save(any(User.class))).thenReturn(saved);
        doNothing().when(emailService).sendWelcome(anyString(), anyString());

        // Act
        UserResponseDto response = userService.save(dto);

        // Assert
        assertNotNull(response);
        assertEquals("John", response.getFirstName());
        assertEquals("john@example.com", response.getEmail());
        verify(emailService).sendWelcome("john@example.com", "John");
    }

    @Test
    void save_missingFirstName_throwsIllegalArgumentException() {
        // Arrange
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("")
                .lastName("Doe")
                .email("john@example.com")
                .phoneNumber("0123456789")
                .nationalID(VALID_NATIONAL_ID)
                .password(VALID_PASSWORD)
                .build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.save(dto));
    }

    @Test
    void save_invalidEmail_throwsIllegalArgumentException() {
        // Arrange
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("John").lastName("Doe")
                .email("not-an-email")
                .phoneNumber("0123456789")
                .nationalID(VALID_NATIONAL_ID)
                .password(VALID_PASSWORD)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.save(dto));
    }

    @Test
    void save_emailAlreadyExists_throwsIllegalArgumentException() {
        // Arrange
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("John").lastName("Doe")
                .email("john@example.com")
                .phoneNumber("0123456789")
                .nationalID(VALID_NATIONAL_ID)
                .password(VALID_PASSWORD)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .build();
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.save(dto));
    }

    @Test
    void save_invalidPhone_throwsIllegalArgumentException() {
        // Arrange
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("John").lastName("Doe")
                .email("john@example.com")
                .phoneNumber("123456789")
                .nationalID(VALID_NATIONAL_ID)
                .password(VALID_PASSWORD)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .build();
        when(userRepository.existsByEmail(anyString())).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.save(dto));
    }

    @Test
    void save_invalidNationalID_throwsIllegalArgumentException() {
        // Arrange
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("John").lastName("Doe")
                .email("john@example.com")
                .phoneNumber("0123456789")
                .nationalID("1234567890123")
                .password(VALID_PASSWORD)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .build();
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(anyString())).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.save(dto));
    }

    @Test
    void save_invalidPassword_throwsIllegalArgumentException() {
        // Arrange
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("John").lastName("Doe")
                .email("john@example.com")
                .phoneNumber("0123456789")
                .nationalID(VALID_NATIONAL_ID)
                .password("weakpw")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .build();
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(anyString())).thenReturn(false);
        when(userRepository.existsByNationalID(anyString())).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.save(dto));
    }

    @Test
    void save_userUnder18_throwsIllegalArgumentException() {
        // Arrange
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("Young").lastName("User")
                .email("young@example.com")
                .phoneNumber("0123456789")
                .nationalID(VALID_NATIONAL_ID)
                .password(VALID_PASSWORD)
                .dateOfBirth(LocalDate.now().minusYears(10))
                .build();
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(anyString())).thenReturn(false);
        when(userRepository.existsByNationalID(anyString())).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.save(dto));
    }

    // ── findById ──────────────────────────────────────────────────────────────

    @Test
    void findById_existingUser_returnsResponseDto() {
        // Arrange
        User user = User.builder()
                .uuid("id-1").firstName("John").lastName("Doe")
                .email("john@example.com").phoneNumber("0123456789")
                .nationalID(VALID_NATIONAL_ID).createdAt(LocalDateTime.now())
                .build();
        when(userRepository.findById("id-1")).thenReturn(Optional.of(user));

        // Act
        UserResponseDto response = userService.findById("id-1");

        // Assert
        assertNotNull(response);
        assertEquals("id-1", response.getUUID());
    }

    @Test
    void findById_notFound_returnsNull() {
        // Arrange
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        // Act
        UserResponseDto response = userService.findById("missing");

        // Assert
        assertNull(response);
    }

    // ── update ────────────────────────────────────────────────────────────────

    @Test
    void update_missingUuid_throwsIllegalArgumentException() {
        // Arrange
        UserRequestDto dto = UserRequestDto.builder().build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.update(dto));
    }

    @Test
    void update_userNotFound_throwsIllegalArgumentException() {
        // Arrange
        UserRequestDto dto = UserRequestDto.builder()
                .uuid("id-999")
                .firstName("Jane").lastName("Smith")
                .email("jane@example.com").phoneNumber("0987654321")
                .nationalID(VALID_NATIONAL_ID).password(VALID_PASSWORD)
                .build();
        when(userRepository.findById("id-999")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.update(dto));
    }

    @Test
    void update_nationalIdChanged_throwsIllegalArgumentException() {
        // Arrange
        User existing = User.builder()
                .uuid("id-1").nationalID(VALID_NATIONAL_ID)
                .email("old@example.com").phoneNumber("0123456789")
                .password(ENCODED_PASSWORD)
                .build();
        UserRequestDto dto = UserRequestDto.builder()
                .uuid("id-1")
                .firstName("Jane").lastName("Smith")
                .email("jane@example.com").phoneNumber("0987654321")
                .nationalID("9101010001086")
                .password(VALID_PASSWORD)
                .build();
        when(userRepository.findById("id-1")).thenReturn(Optional.of(existing));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.update(dto));
    }

    @Test
    void update_wrongPassword_throwsIllegalArgumentException() {
        // Arrange
        User existing = User.builder()
                .uuid("id-1").nationalID(VALID_NATIONAL_ID)
                .email("john@example.com").phoneNumber("0123456789")
                .password(ENCODED_PASSWORD)
                .build();
        UserRequestDto dto = UserRequestDto.builder()
                .uuid("id-1")
                .firstName("John").lastName("Doe")
                .email("john@example.com").phoneNumber("0123456789")
                .nationalID(VALID_NATIONAL_ID)
                .password(VALID_PASSWORD)
                .build();
        when(userRepository.findById("id-1")).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches(VALID_PASSWORD, ENCODED_PASSWORD)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.update(dto));
    }

    @Test
    void update_valid_returnsResponseDto() {
        // Arrange
        User existing = User.builder()
                .uuid("id-1").firstName("John").lastName("Doe")
                .email("john@example.com").phoneNumber("0123456789")
                .nationalID(VALID_NATIONAL_ID).password(ENCODED_PASSWORD)
                .dateOfBirth(LocalDate.of(1990, 1, 1)).createdAt(LocalDateTime.now())
                .build();
        UserRequestDto dto = UserRequestDto.builder()
                .uuid("id-1")
                .firstName("Jane").lastName("Smith")
                .email("jane@example.com").phoneNumber("0987654321")
                .nationalID(VALID_NATIONAL_ID)
                .password(VALID_PASSWORD)
                .dateOfBirth(LocalDate.of(1990, 6, 15))
                .role("USER")
                .build();
        User updated = User.builder()
                .uuid("id-1").firstName("Jane").lastName("Smith")
                .email("jane@example.com").phoneNumber("0987654321")
                .nationalID(VALID_NATIONAL_ID).password(ENCODED_PASSWORD)
                .dateOfBirth(LocalDate.of(1990, 6, 15)).createdAt(existing.getCreatedAt())
                .build();
        when(userRepository.findById("id-1")).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches(VALID_PASSWORD, ENCODED_PASSWORD)).thenReturn(true);
        when(userRepository.save(any(User.class))).thenReturn(updated);

        // Act
        UserResponseDto response = userService.update(dto);

        // Assert
        assertNotNull(response);
        assertEquals("Jane", response.getFirstName());
        assertEquals("jane@example.com", response.getEmail());
    }

    // ── sendOtp ───────────────────────────────────────────────────────────────

    @Test
    void sendOtp_existingEmail_generatesAndSendsOtp() {
        // Arrange
        User user = User.builder().uuid("id-1").email("john@example.com").firstName("John").build();
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(otpStore.generate("john@example.com")).thenReturn("123456");
        doNothing().when(emailService).sendOtp(anyString(), anyString());

        // Act
        userService.sendOtp("john@example.com");

        // Assert
        verify(otpStore).generate("john@example.com");
        verify(emailService).sendOtp("john@example.com", "123456");
    }

    @Test
    void sendOtp_nonExistingEmail_doesNothing() {
        // Arrange
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        // Act
        userService.sendOtp("unknown@example.com");

        // Assert
        verifyNoInteractions(otpStore);
        verifyNoInteractions(emailService);
    }

    // ── resetPassword ─────────────────────────────────────────────────────────

    @Test
    void resetPassword_missingFields_throwsIllegalArgumentException() {
        // Arrange
        ResetPasswordRequestDto dto = new ResetPasswordRequestDto();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.resetPassword(dto));
    }

    @Test
    void resetPassword_invalidPassword_throwsIllegalArgumentException() {
        // Arrange
        ResetPasswordRequestDto dto = new ResetPasswordRequestDto();
        dto.setEmail("john@example.com");
        dto.setOtp("123456");
        dto.setNewPassword("weak");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.resetPassword(dto));
    }

    @Test
    void resetPassword_invalidOtp_throwsIllegalArgumentException() {
        // Arrange
        ResetPasswordRequestDto dto = new ResetPasswordRequestDto();
        dto.setEmail("john@example.com");
        dto.setOtp("000000");
        dto.setNewPassword(VALID_PASSWORD);
        when(otpStore.verify("john@example.com", "000000")).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.resetPassword(dto));
    }

    @Test
    void resetPassword_valid_updatesPassword() {
        // Arrange
        User user = User.builder()
                .uuid("id-1").email("john@example.com").password(ENCODED_PASSWORD).build();
        ResetPasswordRequestDto dto = new ResetPasswordRequestDto();
        dto.setEmail("john@example.com");
        dto.setOtp("123456");
        dto.setNewPassword(VALID_PASSWORD);
        when(otpStore.verify("john@example.com", "123456")).thenReturn(true);
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(VALID_PASSWORD)).thenReturn("$2a$10$newHash");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Act
        userService.resetPassword(dto);

        // Assert
        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode(VALID_PASSWORD);
    }

    // ── migratePlainPasswordIfNeeded ──────────────────────────────────────────

    @Test
    void migratePlainPasswordIfNeeded_userNotFound_returnsFalse() {
        // Arrange
        when(userRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        // Act
        boolean result = userService.migratePlainPasswordIfNeeded("nobody@example.com", "raw");

        // Assert
        assertFalse(result);
    }

    @Test
    void migratePlainPasswordIfNeeded_alreadyBcrypt_returnsFalse() {
        // Arrange
        User user = User.builder().uuid("id-1").password("$2a$10$alreadyEncoded").build();
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));

        // Act
        boolean result = userService.migratePlainPasswordIfNeeded("john@example.com", "plainpw");

        // Assert
        assertFalse(result);
    }

    @Test
    void migratePlainPasswordIfNeeded_plainMatchesStored_returnsTrue() {
        // Arrange
        User user = User.builder().uuid("id-1").email("john@example.com").password("myplainpw").build();
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("myplainpw")).thenReturn(ENCODED_PASSWORD);
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Act
        boolean result = userService.migratePlainPasswordIfNeeded("john@example.com", "myplainpw");

        // Assert
        assertTrue(result);
        verify(passwordEncoder).encode("myplainpw");
        verify(userRepository).save(any(User.class));
    }
}
