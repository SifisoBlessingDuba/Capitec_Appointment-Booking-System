package abs.co.za.domain;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class WorkingHour {
    private String dayOfWeek;
    private LocalTime open;
    private LocalTime close;
}

