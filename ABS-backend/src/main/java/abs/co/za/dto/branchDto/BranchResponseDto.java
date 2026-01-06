package abs.co.za.dto.branchDto;

import abs.co.za.domain.WorkingHour;
import abs.co.za.dto.serviceDto.ServiceResponseDto;
import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BranchResponseDto {
    private String branchId;
    private String branchName;
    private String address;
    private String phoneNumber;
    private String email;
    private List<WorkingHour> workingHours; // List of working hours
    private List<ServiceResponseDto> services; // List of service details
    private List<String> serviceIds; // List of service IDs for frontend reference
}
