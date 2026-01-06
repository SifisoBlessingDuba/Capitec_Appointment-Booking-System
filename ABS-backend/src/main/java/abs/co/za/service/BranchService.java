package abs.co.za.service;

import abs.co.za.domain.Branch;
import abs.co.za.domain.TimeSlot;
import abs.co.za.dto.branchDto.BranchRequestDto;
import abs.co.za.dto.branchDto.BranchResponseDto;
import abs.co.za.factory.BranchFactory;
import abs.co.za.repository.IBranchRepository;
import abs.co.za.util.TimeSlotGenerator;
import abs.co.za.repository.ITimeSlotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDate;

@Service
public class BranchService implements IBranchService {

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
            throw new IllegalArgumentException("User creation failed due to invalid data.");
        }
        Branch saved = branchRepository.save(branch);
        // Auto-generate 30-min time slots for the next 7 days for each working day
        List<TimeSlot> slotsToSave = new java.util.ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = LocalDate.now().plusDays(i);
            slotsToSave.addAll(TimeSlotGenerator.generateTimeSlotsForBranch(saved, date));
        }
        if (!slotsToSave.isEmpty()) {
            timeSlotRepository.saveAll(slotsToSave);
        }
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

    private BranchResponseDto mapToResponseDto(Branch branch) {
        // For demo, services is left empty. You can fetch and map services if needed.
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
