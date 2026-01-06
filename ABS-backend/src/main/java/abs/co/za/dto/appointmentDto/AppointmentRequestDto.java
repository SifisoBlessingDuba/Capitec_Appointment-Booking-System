package abs.co.za.dto.appointmentDto;

import lombok.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRequestDto {
    @NotNull(message = "userId is required")
    private String userId;
    @NotNull(message = "branchId is required")
    private String branchId;
    @NotNull(message = "serviceId is required")
    private String serviceId;
    @NotNull(message = "timeSlotId is required")
    private String timeSlotId;
    @NotNull(message = "reason is required")
    private String reason;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
