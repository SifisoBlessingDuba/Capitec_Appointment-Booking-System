package abs.co.za.service;

import abs.co.za.domain.User;
import abs.co.za.dto.userDto.UserRequestDto;
import abs.co.za.dto.userDto.UserResponseDto;
import abs.co.za.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {
    @Mock
    private IUserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_validDto_returnsResponseDto() {
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .phoneNumber("0123456789")
                .nationalID("1234567890123")
                .password("password123")
                .dateOfBirth(LocalDate.now().minusYears(20))
                .build();
        User user = User.builder()
                .uuid("id-1")
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phoneNumber(dto.getPhoneNumber())
                .nationalID(dto.getNationalID())
                .password(dto.getPassword())
                .dateOfBirth(dto.getDateOfBirth())
                .createdAt(LocalDateTime.now())
                .build();
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(dto.getPhoneNumber())).thenReturn(false);
        when(userRepository.existsByNationalID(dto.getNationalID())).thenReturn(false);
        UserResponseDto response = userService.save(dto);
        assertNotNull(response);
        assertEquals(dto.getFirstName(), response.getFirstName());
        assertEquals(dto.getEmail(), response.getEmail());
    }

    @Test
    void save_missingFields_throwsException() {
        UserRequestDto dto = UserRequestDto.builder().build();
        assertThrows(IllegalArgumentException.class, () -> userService.save(dto));
    }

    @Test
    void findById_existing_returnsResponseDto() {
        User user = User.builder()
                .uuid("id-1")
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .phoneNumber("0123456789")
                .nationalID("1234567890123")
                .password("password123")
                .dateOfBirth(LocalDate.now().minusYears(20))
                .createdAt(LocalDateTime.now())
                .build();
        when(userRepository.findById("id-1")).thenReturn(Optional.of(user));
        UserResponseDto response = userService.findById("id-1");
        assertNotNull(response);
        assertEquals("id-1", response.getUUID());
    }

    @Test
    void findById_notFound_returnsNull() {
        when(userRepository.findById("id-2")).thenReturn(Optional.empty());
        UserResponseDto response = userService.findById("id-2");
        assertNull(response);
    }

    @Test
    void update_validDto_returnsResponseDto() {
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane@example.com")
                .phoneNumber("0987654321")
                .nationalID("1234567890123")
                .password("password456")
                .dateOfBirth(LocalDate.now().minusYears(22))
                .build();
        User existing = User.builder()
                .uuid("id-1")
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .phoneNumber("0123456789")
                .nationalID("1234567890123")
                .password("password123")
                .dateOfBirth(LocalDate.now().minusYears(20))
                .createdAt(LocalDateTime.now())
                .build();
        User updated = User.builder()
                .uuid("id-1")
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phoneNumber(dto.getPhoneNumber())
                .nationalID(dto.getNationalID())
                .password(dto.getPassword())
                .dateOfBirth(dto.getDateOfBirth())
                .createdAt(existing.getCreatedAt())
                .build();
        when(userRepository.findById("id-1")).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenReturn(updated);
        UserResponseDto response = userService.update(dto);
        assertNotNull(response);
        assertEquals("Jane", response.getFirstName());
    }

    @Test
    void update_missingFields_throwsException() {
        UserRequestDto dto = UserRequestDto.builder().build();
        assertThrows(IllegalArgumentException.class, () -> userService.update(dto));
    }
}

