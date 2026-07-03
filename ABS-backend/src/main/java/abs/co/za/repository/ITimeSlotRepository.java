package abs.co.za.repository;

import abs.co.za.domain.TimeSlot;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ITimeSlotRepository extends JpaRepository<TimeSlot, String> {

    @Override
    TimeSlot save(TimeSlot timeSlot);

    @Override
    void deleteById(String id);

    Optional<TimeSlot> findByIdAndIsAvailableTrue(String id);

    @Override
    @NonNull
    Optional<TimeSlot> findById(String id);

    @Override
    @NonNull
    List<TimeSlot> findAll();

    List<TimeSlot> findByBranch_BranchID(String branchId);

    boolean existsByBranch_BranchIDAndStartTimeBetween(String branchId, java.time.LocalDateTime start, java.time.LocalDateTime end);
}
