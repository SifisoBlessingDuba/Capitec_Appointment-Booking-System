package abs.co.za.service;

import abs.co.za.domain.Branch;
import abs.co.za.dto.branchDto.BranchRequestDto;
import abs.co.za.dto.branchDto.BranchResponseDto;
import abs.co.za.repository.IBranchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BranchServiceTest {
    @Mock
    private IBranchRepository branchRepository;

    @InjectMocks
    private BranchService branchService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_validDto_returnsResponseDto() {
        BranchRequestDto dto = BranchRequestDto.builder()
                .branchName("Main Branch")
                .address("123 Main St")
                .phoneNumber("0123456789")
                .build();
        Branch branch = Branch.builder()
                .branchID("id-1")
                .branchName(dto.getBranchName())
                .address(dto.getAddress())
                .phoneNumber(dto.getPhoneNumber())
                .build();
        when(branchRepository.save(any(Branch.class))).thenReturn(branch);
        BranchResponseDto response = branchService.save(dto);
        assertNotNull(response);
        assertEquals(dto.getBranchName(), response.getBranchName());
        assertEquals(dto.getAddress(), response.getAddress());
        assertEquals(dto.getPhoneNumber(), response.getPhoneNumber());
    }

    @Test
    void save_missingFields_throwsException() {
        BranchRequestDto dto = BranchRequestDto.builder().build();
        assertThrows(IllegalArgumentException.class, () -> branchService.save(dto));
    }

    @Test
    void findById_existing_returnsResponseDto() {
        Branch branch = Branch.builder()
                .branchID("id-1")
                .branchName("Main Branch")
                .address("123 Main St")
                .phoneNumber("0123456789")
                .build();
        when(branchRepository.findById("id-1")).thenReturn(Optional.of(branch));
        BranchResponseDto response = branchService.findById("id-1");
        assertNotNull(response);
        assertEquals("id-1", response.getBranchId());
    }

    @Test
    void findById_notFound_returnsNull() {
        when(branchRepository.findById("id-2")).thenReturn(Optional.empty());
        BranchResponseDto response = branchService.findById("id-2");
        assertNull(response);
    }

    @Test
    void findAll_returnsListOfResponseDto() {
        Branch branch = Branch.builder()
                .branchID("id-1")
                .branchName("Main Branch")
                .address("123 Main St")
                .phoneNumber("0123456789")
                .build();
        when(branchRepository.findAll()).thenReturn(List.of(branch));
        List<BranchResponseDto> result = branchService.findAll();
        assertEquals(1, result.size());
        assertEquals("id-1", result.get(0).getBranchId());
    }

    @Test
    void update_throwsUnsupportedOperationException() {
        BranchRequestDto dto = BranchRequestDto.builder().build();
        assertThrows(UnsupportedOperationException.class, () -> branchService.update(dto));
    }

    @Test
    void deleteById_throwsUnsupportedOperationException() {
        assertThrows(UnsupportedOperationException.class, () -> branchService.deleteById("id-1"));
    }
}

