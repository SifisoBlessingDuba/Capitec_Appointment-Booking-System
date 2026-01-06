package abs.co.za.dto.branchDto;

import abs.co.za.domain.WorkingHour;
import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BranchRequestDto {
    private String branchName;
    private String address;
    private String phoneNumber;
    private List<String> serviceIds;
    private List<WorkingHour> workingHours;
    private String email;
}
