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
public class Service {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String ID;
    private String name;
    private String description;
    private List<String> requirements;

}