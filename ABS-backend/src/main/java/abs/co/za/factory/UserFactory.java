package abs.co.za.factory;

import abs.co.za.dto.userDto.UserRequestDto;
import abs.co.za.domain.User;
import abs.co.za.util.Helper;
import java.time.LocalDateTime;
import java.util.UUID;

public class UserFactory {

    public static User createUser(UserRequestDto dto) {
        if (Helper.isNullOrEmpty(dto.getFirstName()) ||
                Helper.isNullOrEmpty(dto.getLastName()) ||
                !Helper.isValidEmail(dto.getEmail()) ||
                !Helper.isValidPhone(dto.getPhoneNumber()) ||
                !Helper.isValidIdNumber(dto.getNationalID()) ||
                !Helper.isValidPassword(dto.getPassword())) {
            return null;
        }

        String uuid = UUID.randomUUID().toString();
        return User.builder()
                .uuid(uuid)
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .dateOfBirth(dto.getDateOfBirth())
                .createdAt(LocalDateTime.now())
                .phoneNumber(dto.getPhoneNumber())
                .nationalID(dto.getNationalID())
                .password(dto.getPassword())
                .role(dto.getRole())
                .build();
    }
}
