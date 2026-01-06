package abs.co.za.service;

import abs.co.za.dto.timeSlotDto.TimeSlotRequestDto;
import abs.co.za.dto.timeSlotDto.TimeSlotResponseDto;

import java.util.List;

public interface ITimeSlotService {
    TimeSlotResponseDto save(TimeSlotRequestDto dto);
    TimeSlotResponseDto update(TimeSlotRequestDto dto, String id);
    TimeSlotResponseDto findById(String id);
    List<TimeSlotResponseDto> findAll();
    void deleteById(String id);

    List<TimeSlotResponseDto> findByBranchId(String branchId);

    List<TimeSlotResponseDto> getAvailableTimeSlotsForBranch(String branchId, int daysAhead);
}
