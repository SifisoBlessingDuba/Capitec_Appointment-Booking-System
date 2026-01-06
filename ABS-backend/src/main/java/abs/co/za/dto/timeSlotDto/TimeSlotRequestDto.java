package abs.co.za.dto.timeSlotDto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeSlotRequestDto {
    private String branchId;
    private Boolean isAvailable;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
