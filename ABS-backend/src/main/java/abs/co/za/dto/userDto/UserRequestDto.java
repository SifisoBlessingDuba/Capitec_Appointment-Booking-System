package abs.co.za.dto.userDto;

import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDto {
    private String uuid;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String nationalID;
    private String password;
    private String role;
    private LocalDate dateOfBirth;
}
