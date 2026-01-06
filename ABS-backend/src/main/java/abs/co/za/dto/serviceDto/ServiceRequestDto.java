package abs.co.za.dto.serviceDto;

import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceRequestDto {
    private String name;
    private String description;
    private List<String> requirements; // List of requirements for the service
}

