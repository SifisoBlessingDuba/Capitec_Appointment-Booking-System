package abs.co.za.domain;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@ToString
@Builder
@Entity
public class Branch {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String branchID;
    private String branchName;
    private String address;
    private String phoneNumber;
    @ElementCollection
    @CollectionTable(name = "branch_working_hours", joinColumns = @JoinColumn(name = "branch_id"))
    private List<WorkingHour> workingHours;
    private String email;

    @OneToMany(mappedBy = "branch", cascade = CascadeType.ALL)
    private List<TimeSlot> timeSlots;

    @OneToMany(mappedBy = "branch", cascade = CascadeType.ALL)
    private List<Appointment> appointments;
}
