package abs.co.za.service;

import abs.co.za.dto.branchDto.BranchRequestDto;
import abs.co.za.dto.branchDto.BranchResponseDto;

import java.util.List;

import java.time.LocalDate;

public interface IBranchService {
    BranchResponseDto save(BranchRequestDto dto);
    BranchResponseDto update(BranchRequestDto dto);
    BranchResponseDto findById(String id);
    List<BranchResponseDto> findAll();
    void deleteById(String id);
    void ensureTimeSlotsForDate(String branchId, LocalDate date);
}
