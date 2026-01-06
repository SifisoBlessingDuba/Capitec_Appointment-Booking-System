package abs.co.za.dto.appointmentDto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentResponseDto {
    private String id;
    private String userId;
    private String branchId;
    private String serviceId;
    private String timeSlotId;
    private String reason;
    private LocalDateTime createdAt;
}

