package abs.co.za.service;

import abs.co.za.domain.Branch;
import abs.co.za.domain.TimeSlot;
import abs.co.za.dto.branchDto.BranchRequestDto;
import abs.co.za.dto.branchDto.BranchResponseDto;
import abs.co.za.factory.BranchFactory;
import abs.co.za.repository.IBranchRepository;
import abs.co.za.util.TimeSlotGenerator;
import abs.co.za.repository.ITimeSlotRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BranchService implements IBranchService {

    private static final int SLOT_WINDOW_DAYS = 14;

    private final IBranchRepository branchRepository;
    private final ITimeSlotRepository timeSlotRepository;

    @Autowired
    public BranchService(IBranchRepository branchRepository, ITimeSlotRepository timeSlotRepository) {
        this.branchRepository = branchRepository;
        this.timeSlotRepository = timeSlotRepository;
    }

    @Override
    public BranchResponseDto findById(String id) {
        return branchRepository.findById(id)
                .map(this::mapToResponseDto)
                .orElse(null);
    }

    @Override
    public List<BranchResponseDto> findAll() {
        return branchRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public BranchResponseDto save(BranchRequestDto dto) {
        Branch branch = BranchFactory.createBranch(dto);
        if (branch == null) {
            throw new IllegalArgumentException("Branch creation failed due to invalid data.");
        }
        Branch saved = branchRepository.save(branch);
        log.info("Branch created: {}", saved.getBranchID());
        generateSlotsForWindow(saved, LocalDate.now(), SLOT_WINDOW_DAYS);
        return mapToResponseDto(saved);
    }

    @Override
    public BranchResponseDto update(BranchRequestDto dto) {
        throw new UnsupportedOperationException("Updating Branch is restricted to administrators");
    }

    @Override
    public void deleteById(String id) {
        throw new UnsupportedOperationException("Deleting Branch is restricted to administrators");
    }

    @Override
    public void ensureTimeSlotsForDate(String branchId, LocalDate date) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new IllegalArgumentException("Branch not found"));
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.atTime(LocalTime.MAX);
        boolean exists = timeSlotRepository
                .existsByBranch_BranchIDAndStartTimeBetween(branchId, dayStart, dayEnd);
        if (!exists) {
            generateSlotsForWindow(branch, date, 1);
        }
    }

    private void generateSlotsForWindow(Branch branch, LocalDate from, int days) {
        List<TimeSlot> slots = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate date = from.plusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.atTime(LocalTime.MAX);
            boolean exists = timeSlotRepository
                    .existsByBranch_BranchIDAndStartTimeBetween(branch.getBranchID(), dayStart, dayEnd);
            if (!exists) {
                slots.addAll(TimeSlotGenerator.generateTimeSlotsForBranch(branch, date));
            }
        }
        if (!slots.isEmpty()) {
            timeSlotRepository.saveAll(slots);
        }
    }

    private BranchResponseDto mapToResponseDto(Branch branch) {
        return BranchResponseDto.builder()
                .branchId(branch.getBranchID())
                .branchName(branch.getBranchName())
                .address(branch.getAddress())
                .phoneNumber(branch.getPhoneNumber())
                .email(branch.getEmail())
                .workingHours(branch.getWorkingHours())
                .services(List.of())
                .build();
    }
}
