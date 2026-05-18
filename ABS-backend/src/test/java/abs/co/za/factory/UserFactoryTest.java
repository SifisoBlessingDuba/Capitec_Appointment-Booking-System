package abs.co.za.factory;

import abs.co.za.dto.userDto.UserRequestDto;
import abs.co.za.domain.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class UserFactoryTest {

    @Test
    void createUserSuccess() {
        
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("Sifiso")
                .lastName("Duba")
                .email("sifiso@gmail.com")
                .phoneNumber("0835551234")
                .nationalID("9901011234567")
                .dateOfBirth(LocalDate.now().minusYears(20))
                .password("Sifiso@1234")
                .role("USER")
                .build();
        
        User user = UserFactory.createUser(dto);
        
        assertNotNull(user, "User should not be null for valid input");
        assertNotNull(user.getUuid(), "uuid should be generated");
        assertFalse(user.getUuid().isEmpty(), "uuid should not be empty");
        assertEquals("Sifiso", user.getFirstName());
        assertEquals("Duba", user.getLastName());
        assertEquals("sifiso@gmail.com", user.getEmail());
        assertEquals("0835551234", user.getPhoneNumber());
        assertEquals("9901011234567", user.getNationalID());
        assertEquals("Sifiso@1234", user.getPassword());
    }

    @Test
    void createUserInvalidEmail() {
        
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("Sifiso")
                .lastName("Duba")
                .email("invalidEmail")
                .phoneNumber("0835551234")
                .nationalID("9901011234567")
                .dateOfBirth(LocalDate.now().minusYears(20))
                .password("Sifiso@1234")
                .role("USER")
                .build();
        
        User user = UserFactory.createUser(dto);
        
        assertNull(user, "User should be null for invalid email");
    }

    @Test
    void createUserEmptyFirstName() {
        
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("")
                .lastName("Duba")
                .email("sifiso@gmail.com")
                .phoneNumber("0835551234")
                .nationalID("9901011234567")
                .dateOfBirth(LocalDate.now().minusYears(20))
                .password("Sifiso@1234")
                .role("USER")
                .build();
        
        User user = UserFactory.createUser(dto);
        
        assertNull(user, "User should be null if first name is empty");
    }

    @Test
    void createUserNullLastName() {
        
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("Sifiso")
                .lastName(null)
                .email("sifiso@gmail.com")
                .phoneNumber("0835551234")
                .nationalID("9901011234567")
                .dateOfBirth(LocalDate.now().minusYears(20))
                .password("Sifiso@1234")
                .role("USER")
                .build();
        
        User user = UserFactory.createUser(dto);
        
        assertNull(user, "User should be null if last name is null");
    }

    @Test
    void createUserEmptyPhoneNumber() {
        
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("Sifiso")
                .lastName("Duba")
                .email("sifiso@gmail.com")
                .phoneNumber("")
                .nationalID("9901011234567")
                .dateOfBirth(LocalDate.now().minusYears(20))
                .password("Sifiso@1234")
                .role("USER")
                .build();
        
        User user = UserFactory.createUser(dto);
        
        assertNull(user, "User should be null if phone number is empty");
    }

    @Test
    void createUserEmptyNationalID() {
        
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("Sifiso")
                .lastName("Duba")
                .email("sifiso@gmail.com")
                .phoneNumber("0835551234")
                .nationalID("")
                .dateOfBirth(LocalDate.now().minusYears(20))
                .password("Sifiso@1234")
                .role("USER")

                .build();
        
        User user = UserFactory.createUser(dto);
        
        assertNull(user, "User should be null if national ID is empty");
    }
    @Test
    void createUserInvalidPassword() {
        
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("Sifiso")
                .lastName("Duba")
                .email("sifiso@gmail.com")
                .phoneNumber("0835551234")
                .nationalID("9901011234567")
                .dateOfBirth(LocalDate.now().minusYears(20))
                .password("Sifiso")
                .role("USER")
                .build();

        User user = UserFactory.createUser(dto);
        
        assertNull(user, "User should be null if password is invalid");
    }
    @Test
    void createUserEmptyPassword() {
        UserRequestDto dto = UserRequestDto.builder()
                .firstName("Sifiso")
                .lastName("Duba")
                .email("sifiso@gmail.com")
                .phoneNumber("0835551234")
                .nationalID("9901011234567")
                .dateOfBirth(LocalDate.now().minusYears(20))
                .password("")
                .role("USER")
                .build();

        User user = UserFactory.createUser(dto);
        
        assertNull(user, "User should be null if password is empty");
    }
}
