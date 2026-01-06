package abs.co.za.dto.serviceDto;

import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceResponseDto {
    private String id;
    private String name;
    private String description;
    private List<String> requirements;
}

