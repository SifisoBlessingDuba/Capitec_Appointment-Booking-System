package abs.co.za.service;

import abs.co.za.dto.branchDto.BranchRequestDto;
import abs.co.za.dto.branchDto.BranchResponseDto;

import java.util.List;

public interface IBranchService {
    BranchResponseDto save(BranchRequestDto dto);
    BranchResponseDto update(BranchRequestDto dto);
    BranchResponseDto findById(String id);
    List<BranchResponseDto> findAll();
    void deleteById(String id);
}
