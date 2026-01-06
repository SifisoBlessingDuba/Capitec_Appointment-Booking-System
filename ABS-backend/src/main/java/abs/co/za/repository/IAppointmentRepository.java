package abs.co.za.repository;

import abs.co.za.domain.Appointment;
import abs.co.za.domain.TimeSlot;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface IAppointmentRepository extends JpaRepository<@NonNull Appointment, @NonNull String> {
    @Override
    Appointment save (Appointment appointment);

    @Override
    void deleteById(String id);

    boolean existsByTimeSlot(TimeSlot timeSlot);

    @Override
    @NonNull
    Optional<Appointment> findById(String id);

    @Override
    @NonNull
    List<Appointment> findAll();

    List<Appointment> findByUser_Uuid(String userId);
}
