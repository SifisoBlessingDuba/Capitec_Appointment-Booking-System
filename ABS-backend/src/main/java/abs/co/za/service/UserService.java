package abs.co.za.service;

import abs.co.za.domain.User;
import abs.co.za.dto.userDto.ResetPasswordRequestDto;
import abs.co.za.dto.userDto.UserRequestDto;
import abs.co.za.dto.userDto.UserResponseDto;
import abs.co.za.factory.UserFactory;
import abs.co.za.repository.IUserRepository;
import abs.co.za.util.Helper;
import abs.co.za.util.OtpStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class UserService implements IUserService {

    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final OtpStore otpStore;

    @Autowired
    public UserService(IUserRepository userRepository, PasswordEncoder passwordEncoder,
                       EmailService emailService, OtpStore otpStore) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.otpStore = otpStore;
    }

    @Override
    public UserResponseDto save(UserRequestDto dto) {
        validateNewUser(dto);
        String encodedPassword = passwordEncoder.encode(dto.getPassword());
        dto.setPassword(encodedPassword);
        User user = UserFactory.createUser(dto);
        if (user == null) {
            throw new IllegalArgumentException("User creation failed due to invalid data.");
        }
        User saved = userRepository.save(user);
        log.info("User created: {}", saved.getEmail());
        emailService.sendWelcome(saved.getEmail(), saved.getFirstName());
        return mapToResponseDto(saved);
    }

    @Override
    public UserResponseDto update(UserRequestDto dto) {
        if (Helper.isNullOrEmpty(dto.getUuid())) {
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
        if (!passwordEncoder.matches(dto.getPassword(), existing.getPassword())) {
            throw new IllegalArgumentException("Incorrect password.");
        }
        existing.setFirstName(dto.getFirstName());
        existing.setLastName(dto.getLastName());
        existing.setEmail(dto.getEmail());
        existing.setPhoneNumber(dto.getPhoneNumber());
        existing.setRole(dto.getRole());
        existing.setDateOfBirth(dto.getDateOfBirth());
        User saved = userRepository.save(existing);
        log.info("User updated: {}", saved.getEmail());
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

    @Override
    public void sendOtp(String email) {
        // Always respond the same way — don't reveal whether the email exists
        userRepository.findByEmail(email).ifPresent(user -> {
            String otp = otpStore.generate(email);
            emailService.sendOtp(email, otp);
            log.info("OTP sent for: {}", email);
        });
    }

    @Override
    public void resetPassword(ResetPasswordRequestDto dto) {
        if (dto.getEmail() == null || dto.getOtp() == null || dto.getNewPassword() == null) {
            throw new IllegalArgumentException("Email, OTP and new password are required.");
        }
        if (!Helper.isValidPassword(dto.getNewPassword())) {
            throw new IllegalArgumentException("Password does not meet required format.");
        }
        if (!otpStore.verify(dto.getEmail(), dto.getOtp())) {
            log.warn("Invalid or expired OTP attempt for: {}", dto.getEmail());
            throw new IllegalArgumentException("Invalid or expired OTP.");
        }
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
        log.info("Password reset for: {}", dto.getEmail());
    }

    private void validateNewUser(UserRequestDto dto) {
        if (Helper.isNullOrEmpty(dto.getFirstName()) || Helper.isNullOrEmpty(dto.getLastName()) ||
            Helper.isNullOrEmpty(dto.getEmail()) || Helper.isNullOrEmpty(dto.getPhoneNumber()) ||
            Helper.isNullOrEmpty(dto.getNationalID()) || Helper.isNullOrEmpty(dto.getPassword())) {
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

    private boolean isAtLeast18(LocalDate dob) {
        return dob.isBefore(LocalDate.now().minusYears(18));
    }
}
