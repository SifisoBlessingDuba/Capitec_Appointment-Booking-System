package abs.co.za.service;

import abs.co.za.domain.User;
import abs.co.za.dto.userDto.UserLoginRequestDto;
import abs.co.za.dto.userDto.UserRequestDto;
import abs.co.za.dto.userDto.UserResponseDto;
import abs.co.za.factory.UserFactory;
import abs.co.za.repository.IUserRepository;
import abs.co.za.util.Helper;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService implements IUserService {

    private final IUserRepository userRepository;

    @Autowired
    public UserService(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserResponseDto save(UserRequestDto dto) {
        // 1.1 Required fields and business rules (uniqueness, etc.)
        if (isBlank(dto.getFirstName()) || isBlank(dto.getLastName()) || isBlank(dto.getEmail()) ||
            isBlank(dto.getPhoneNumber()) || isBlank(dto.getNationalID()) || isBlank(dto.getPassword())) {
            throw new IllegalArgumentException("All required fields must be provided.");
        }
        if (!Helper.isValidEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email already exists.");
        }
        if (!Helper.isValidPhone(dto.getPhoneNumber())) {
            throw new IllegalArgumentException("Invalid phone number.");
        }
        if (userRepository.existsByPhoneNumber(dto.getPhoneNumber())) {
            throw new IllegalArgumentException("Phone number already exists.");
        }
        if (!Helper.isValidIdNumber(dto.getNationalID())) {
            throw new IllegalArgumentException("Invalid national ID.");
        }
        if (userRepository.existsByNationalID(dto.getNationalID())) {
            throw new IllegalArgumentException("National ID already exists.");
        }
        if (dto.getDateOfBirth() == null || dto.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth must not be in the future.");
        }
        if (!isAtLeast18(dto.getDateOfBirth())) {
            throw new IllegalArgumentException("User must be at least 18 years old.");
        }
        if (!Helper.isValidPassword(dto.getPassword())) {
            throw new IllegalArgumentException("Password does not meet required format.");
        }
        // Use UserFactory for creation
        User user = UserFactory.createUser(dto);
        if (user == null) {
            throw new IllegalArgumentException("User creation failed due to invalid data.");
        }
        User saved = userRepository.save(user);
        return mapToResponseDto(saved);
    }

    @Override
    public UserResponseDto update(UserRequestDto dto) {
        if (dto.getUuid() == null || dto.getUuid().isEmpty()) {
            throw new IllegalArgumentException("User ID (uuid) is required for update.");
        }
        Optional<User> existingOpt = userRepository.findById(dto.getUuid());
        if (existingOpt.isEmpty()) {
            throw new IllegalArgumentException("User not found or already deleted.");
        }
        User existing = existingOpt.get();
        // Only allow update of allowed fields
        if (!Helper.isValidEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (!Helper.isValidPhone(dto.getPhoneNumber())) {
            throw new IllegalArgumentException("Invalid phone number.");
        }
        // National ID and createdAt cannot be updated
        if (!existing.getNationalID().equals(dto.getNationalID())) {
            throw new IllegalArgumentException("National ID cannot be updated.");
        }
        // Password regex validation
        if (!Helper.isValidPassword(dto.getPassword())) {
            throw new IllegalArgumentException("Password does not meet required format.");
        }
        existing.setFirstName(dto.getFirstName());
        existing.setLastName(dto.getLastName());
        existing.setEmail(dto.getEmail());
        existing.setPhoneNumber(dto.getPhoneNumber());
        existing.setPassword(dto.getPassword());
        existing.setRole(dto.getRole());
        existing.setDateOfBirth(dto.getDateOfBirth());
        User saved = userRepository.save(existing);
        return mapToResponseDto(saved);
    }

    @Override
    public UserResponseDto findById(String id) {
        return userRepository.findById(id)
                .map(this::mapToResponseDto)
                .orElse(null);
    }

    @Override
    public List<UserResponseDto> findAll() {
        return userRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    @Override
    public UserResponseDto verifyLogin(UserLoginRequestDto loginDto) {
        if (isBlank(loginDto.getEmail()) || isBlank(loginDto.getPassword())) {
            throw new IllegalArgumentException("Email and password are required.");
        }
        // Query the database for a user with matching email and password
        Optional<User> userOpt = userRepository.findAll().stream()
            .filter(u -> u.getEmail().equals(loginDto.getEmail()) && u.getPassword().equals(loginDto.getPassword()))
            .findFirst();
        if (userOpt.isPresent()) {
            return mapToResponseDto(userOpt.get());
        } else {
            throw new IllegalArgumentException("Invalid email or password.");
        }
    }

    private UserResponseDto mapToResponseDto(User user) {
        return UserResponseDto.builder()
                .UUID(user.getUuid())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .nationalID(user.getNationalID())
                .role(user.getRole())
                .dateOfBirth(user.getDateOfBirth())
                .createdAt(user.getCreatedAt())
                .build();
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private boolean isAtLeast18(LocalDate dob) {
        return dob.isBefore(LocalDate.now().minusYears(18));
    }
}
