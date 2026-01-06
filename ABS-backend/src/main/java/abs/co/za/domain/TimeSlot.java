package abs.co.za.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;


@Getter
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@ToString
@Builder
@Entity

public class TimeSlot {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean isAvailable;
    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @OneToOne(mappedBy = "timeSlot", cascade = CascadeType.ALL)
    private Appointment appointment;

    public void setIsAvailable(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }
}
