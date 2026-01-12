package abs.co.za.dto.userDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDto {
    private String UUID;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String nationalID;
    private String role;
    private LocalDate dateOfBirth;
    private LocalDateTime createdAt;
}
