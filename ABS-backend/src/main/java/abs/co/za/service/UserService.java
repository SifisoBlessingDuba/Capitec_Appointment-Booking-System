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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class UserService implements IUserService {

    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(IUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponseDto save(UserRequestDto dto) {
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
        String encodedPassword = passwordEncoder.encode(dto.getPassword());
        dto.setPassword(encodedPassword);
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
        if (!Helper.isValidEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (!Helper.isValidPhone(dto.getPhoneNumber())) {
            throw new IllegalArgumentException("Invalid phone number.");
        }
        if (!existing.getNationalID().equals(dto.getNationalID())) {
            throw new IllegalArgumentException("National ID cannot be updated.");
        }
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
        Optional<User> userOpt = userRepository.findByEmail(loginDto.getEmail());
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
                return mapToResponseDto(user);
            }
        }
        throw new IllegalArgumentException("Invalid email or password.");
    }

    @Override
    public UserResponseDto findByEmail(String email) {
        return userRepository.findByEmail(email).map(this::mapToResponseDto).orElse(null);
    }

    @Override
    public boolean migratePlainPasswordIfNeeded(String email, String rawPassword) {
        Optional<User> uopt = userRepository.findByEmail(email);
        if (uopt.isEmpty()) return false;
        User u = uopt.get();
        String stored = u.getPassword();
        if (stored != null && stored.startsWith("$2")) return false;
        if (stored != null && stored.equals(rawPassword)) {
            String encoded = passwordEncoder.encode(rawPassword);
            u.setPassword(encoded);
            userRepository.save(u);
            return true;
        }
        return false;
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
