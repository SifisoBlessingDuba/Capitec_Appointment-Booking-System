package abs.co.za.service;

import abs.co.za.domain.Branch;
import abs.co.za.domain.TimeSlot;
import abs.co.za.dto.timeSlotDto.TimeSlotRequestDto;
import abs.co.za.dto.timeSlotDto.TimeSlotResponseDto;
import abs.co.za.repository.IBranchRepository;
import abs.co.za.repository.ITimeSlotRepository;
import abs.co.za.util.WorkingHourUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TimeSlotService implements ITimeSlotService {

    private final ITimeSlotRepository timeSlotRepository;
    private final IBranchRepository branchRepository;

    @Autowired
    public TimeSlotService(ITimeSlotRepository timeSlotRepository, IBranchRepository branchRepository) {
        this.timeSlotRepository = timeSlotRepository;
        this.branchRepository = branchRepository;
    }

    @Override
    public List<TimeSlotResponseDto> findAll() {
        return timeSlotRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public TimeSlotResponseDto findById(String id) {
        return timeSlotRepository.findById(id)
                .map(this::mapToResponseDto)
                .orElse(null);
    }

    @Override
    public TimeSlotResponseDto update(TimeSlotRequestDto dto, String id) {
        if (dto == null || dto.getStartTime() == null || dto.getEndTime() == null || dto.getIsAvailable() == null) {
            throw new IllegalArgumentException("All required fields must be provided.");
        }
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("TimeSlot ID is required for update.");
        }
        TimeSlot existing = timeSlotRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("TimeSlot not found"));
        TimeSlot updated = TimeSlot.builder()
                .id(existing.getId())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .isAvailable(dto.getIsAvailable())
                .branch(existing.getBranch())
                .appointment(existing.getAppointment())
                .build();
        TimeSlot saved = timeSlotRepository.save(updated);
        return mapToResponseDto(saved);
    }

    @Override
    public TimeSlotResponseDto save(TimeSlotRequestDto dto) {
        if (dto == null || dto.getStartTime() == null || dto.getEndTime() == null || dto.getIsAvailable() == null) {
            throw new IllegalArgumentException("All required fields must be provided.");
        }
        TimeSlot timeSlot = TimeSlot.builder()
                .id(UUID.randomUUID().toString())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .isAvailable(dto.getIsAvailable())
                .build();

        Branch branch = branchRepository.findById(dto.getBranchId())
                .orElseThrow(() -> new IllegalArgumentException("Branch not found for timeslot"));
        if (!WorkingHourUtil.isTimeSlotWithinWorkingHours(branch, dto.getStartTime(), dto.getEndTime())) {
            throw new IllegalArgumentException("TimeSlot is outside branch working hours");
        }
        TimeSlot saved = timeSlotRepository.save(timeSlot);
        return mapToResponseDto(saved);
    }

    @Override
    public void deleteById(String id) {
        throw new UnsupportedOperationException(
                "Time slots cannot be deleted"
        );
    }

    @Override
    public List<TimeSlotResponseDto> findByBranchId(String branchId) {
        return timeSlotRepository.findByBranch_BranchID(branchId)
                .stream()
                .map(this::mapToResponseDto)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public List<TimeSlotResponseDto> getAvailableTimeSlotsForBranch(String branchId, int daysAhead) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new IllegalArgumentException("Branch not found"));

        java.util.Set<LocalDateTime> bookedStartTimes = timeSlotRepository.findByBranch_BranchID(branchId)
                .stream()
                .filter(ts -> !ts.isAvailable())
                .map(TimeSlot::getStartTime)
                .collect(java.util.stream.Collectors.toSet());

        List<TimeSlotResponseDto> availableSlots = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < daysAhead; i++) {
            LocalDate date = today.plusDays(i);
            List<TimeSlot> generatedSlots = abs.co.za.util.TimeSlotGenerator.generateTimeSlotsForBranch(branch, date);
            for (TimeSlot slot : generatedSlots) {
                if (slot.getStartTime().isAfter(now) && !bookedStartTimes.contains(slot.getStartTime())) {
                    availableSlots.add(mapToResponseDto(slot));
                }
            }
        }
        return availableSlots;
    }

    private TimeSlotResponseDto mapToResponseDto(TimeSlot timeSlot) {
        return TimeSlotResponseDto.builder()
                .id(timeSlot.getId())
                .startTime(timeSlot.getStartTime())
                .endTime(timeSlot.getEndTime())
                .isAvailable(timeSlot.isAvailable())
                .branchId(timeSlot.getBranch() != null ? timeSlot.getBranch().getBranchID() : null)
                .build();
    }
}
