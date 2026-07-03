package abs.co.za.service;

import abs.co.za.domain.Branch;
import abs.co.za.dto.branchDto.BranchRequestDto;
import abs.co.za.dto.branchDto.BranchResponseDto;
import abs.co.za.repository.IBranchRepository;
import abs.co.za.repository.ITimeSlotRepository;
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

    @Mock private IBranchRepository branchRepository;
    @Mock private ITimeSlotRepository timeSlotRepository;

    @InjectMocks
    private BranchService branchService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ── save ─────────────────────────────────────────────────────────────────

    @Test
    void save_validDto_returnsResponseDto() {
        // Arrange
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
        // existsByBranch_BranchIDAndStartTimeBetween defaults to false — no slots generated
        // (branch has no working hours so TimeSlotGenerator returns empty list regardless)

        // Act
        BranchResponseDto response = branchService.save(dto);

        // Assert
        assertNotNull(response);
        assertEquals("Main Branch", response.getBranchName());
        assertEquals("123 Main St", response.getAddress());
        assertEquals("0123456789", response.getPhoneNumber());
    }

    @Test
    void save_missingBranchName_throwsIllegalArgumentException() {
        // Arrange
        BranchRequestDto dto = BranchRequestDto.builder().build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> branchService.save(dto));
    }

    // ── findById ──────────────────────────────────────────────────────────────

    @Test
    void findById_existing_returnsResponseDto() {
        // Arrange
        Branch branch = Branch.builder()
                .branchID("id-1").branchName("Main Branch")
                .address("123 Main St").phoneNumber("0123456789").build();
        when(branchRepository.findById("id-1")).thenReturn(Optional.of(branch));

        // Act
        BranchResponseDto response = branchService.findById("id-1");

        // Assert
        assertNotNull(response);
        assertEquals("id-1", response.getBranchId());
    }

    @Test
    void findById_notFound_returnsNull() {
        // Arrange
        when(branchRepository.findById("missing")).thenReturn(Optional.empty());

        // Act
        BranchResponseDto response = branchService.findById("missing");

        // Assert
        assertNull(response);
    }

    // ── findAll ───────────────────────────────────────────────────────────────

    @Test
    void findAll_returnsAllBranches() {
        // Arrange
        Branch branch = Branch.builder()
                .branchID("id-1").branchName("Main Branch")
                .address("123 Main St").phoneNumber("0123456789").build();
        when(branchRepository.findAll()).thenReturn(List.of(branch));

        // Act
        List<BranchResponseDto> result = branchService.findAll();

        // Assert
        assertEquals(1, result.size());
        assertEquals("id-1", result.get(0).getBranchId());
    }

    // ── ensureTimeSlotsForDate ─────────────────────────────────────────────────

    @Test
    void ensureTimeSlotsForDate_branchNotFound_throwsIllegalArgumentException() {
        // Arrange
        when(branchRepository.findById("missing")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> branchService.ensureTimeSlotsForDate("missing", java.time.LocalDate.now()));
    }

    @Test
    void ensureTimeSlotsForDate_slotsAlreadyExist_doesNotGenerate() {
        // Arrange
        Branch branch = Branch.builder().branchID("id-1").branchName("Test").build();
        when(branchRepository.findById("id-1")).thenReturn(Optional.of(branch));
        when(timeSlotRepository.existsByBranch_BranchIDAndStartTimeBetween(any(), any(), any()))
                .thenReturn(true);

        // Act
        branchService.ensureTimeSlotsForDate("id-1", java.time.LocalDate.now());

        // Assert
        verify(timeSlotRepository, never()).saveAll(any());
    }

    // ── update / deleteById ───────────────────────────────────────────────────

    @Test
    void update_throwsUnsupportedOperationException() {
        // Arrange
        BranchRequestDto dto = BranchRequestDto.builder().build();

        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> branchService.update(dto));
    }

    @Test
    void deleteById_throwsUnsupportedOperationException() {
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> branchService.deleteById("id-1"));
    }
}
