package abs.co.za.factory;

import abs.co.za.dto.userDto.UserRequestDto;
import abs.co.za.domain.User;
import abs.co.za.util.Helper;
import java.time.LocalDateTime;
import java.util.UUID;

public class UserFactory {

    public static User createUser(UserRequestDto dto) {
        if (Helper.isNullOrEmpty(dto.getFirstName())) return null;
        if (Helper.isNullOrEmpty(dto.getLastName())) return null;
        if (!Helper.isValidEmail(dto.getEmail())) return null;
        if (!Helper.isValidPhone(dto.getPhoneNumber())) return null;
        if (!Helper.isValidIdNumber(dto.getNationalID())) return null;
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
