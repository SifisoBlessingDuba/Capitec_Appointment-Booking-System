package abs.co.za.service;

import abs.co.za.domain.Branch;
import abs.co.za.domain.TimeSlot;
import abs.co.za.domain.WorkingHour;
import abs.co.za.dto.timeSlotDto.TimeSlotRequestDto;
import abs.co.za.dto.timeSlotDto.TimeSlotResponseDto;
import abs.co.za.repository.IBranchRepository;
import abs.co.za.repository.ITimeSlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TimeSlotServiceTest {
    @Mock
    private ITimeSlotRepository timeSlotRepository;

    @Mock
    private IBranchRepository branchRepository;

    @InjectMocks
    private TimeSlotService timeSlotService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_validDto_returnsResponseDto() {
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusHours(1);

        List<WorkingHour> allDay = Arrays.stream(DayOfWeek.values())
                .map(d -> new WorkingHour(d.name(), LocalTime.of(0, 0), LocalTime.of(23, 59)))
                .collect(Collectors.toList());
        Branch branch = Branch.builder()
                .branchID("branch-1")
                .branchName("Test Branch")
                .workingHours(allDay)
                .build();

        TimeSlotRequestDto dto = TimeSlotRequestDto.builder()
                .startTime(start)
                .endTime(end)
                .isAvailable(true)
                .branchId("branch-1")
                .build();
        TimeSlot timeSlot = TimeSlot.builder()
                .id("id-1")
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .isAvailable(dto.getIsAvailable())
                .build();
        when(branchRepository.findById("branch-1")).thenReturn(Optional.of(branch));
        when(timeSlotRepository.save(any(TimeSlot.class))).thenReturn(timeSlot);
        TimeSlotResponseDto response = timeSlotService.save(dto);
        assertNotNull(response);
        assertEquals(dto.getStartTime(), response.getStartTime());
        assertEquals(dto.getEndTime(), response.getEndTime());
        assertEquals(dto.getIsAvailable(), response.isAvailable());
    }

    @Test
    void save_missingFields_throwsException() {
        TimeSlotRequestDto dto = TimeSlotRequestDto.builder().build();
        assertThrows(IllegalArgumentException.class, () -> timeSlotService.save(dto));
    }

    @Test
    void findById_existing_returnsResponseDto() {
        TimeSlot timeSlot = TimeSlot.builder()
                .id("id-1")
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(1))
                .isAvailable(true)
                .build();
        when(timeSlotRepository.findById("id-1")).thenReturn(Optional.of(timeSlot));
        TimeSlotResponseDto response = timeSlotService.findById("id-1");
        assertNotNull(response);
        assertEquals("id-1", response.getId());
    }

    @Test
    void findById_notFound_returnsNull() {
        when(timeSlotRepository.findById("id-2")).thenReturn(Optional.empty());
        TimeSlotResponseDto response = timeSlotService.findById("id-2");
        assertNull(response);
    }

    @Test
    void findAll_returnsListOfResponseDto() {
        TimeSlot timeSlot = TimeSlot.builder()
                .id("id-1")
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(1))
                .isAvailable(true)
                .build();
        when(timeSlotRepository.findAll()).thenReturn(List.of(timeSlot));
        List<TimeSlotResponseDto> result = timeSlotService.findAll();
        assertEquals(1, result.size());
        assertEquals("id-1", result.get(0).getId());
    }

    @Test
    void update_validDto_returnsResponseDto() {
        TimeSlotRequestDto dto = TimeSlotRequestDto.builder()
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(1))
                .isAvailable(false)
                .build();
        TimeSlot existing = TimeSlot.builder()
                .id("id-1")
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(1))
                .isAvailable(true)
                .build();
        TimeSlot updated = TimeSlot.builder()
                .id("id-1")
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .isAvailable(dto.getIsAvailable())
                .build();
        when(timeSlotRepository.findById("id-1")).thenReturn(Optional.of(existing));
        when(timeSlotRepository.save(any(TimeSlot.class))).thenReturn(updated);
        TimeSlotResponseDto response = timeSlotService.update(dto, "id-1");
        assertNotNull(response);
        assertEquals(dto.getIsAvailable(), response.isAvailable());
    }

    @Test
    void update_missingFields_throwsException() {
        TimeSlotRequestDto dto = TimeSlotRequestDto.builder().build();
        assertThrows(IllegalArgumentException.class, () -> timeSlotService.update(dto, "id-1"));
    }

    @Test
    void update_notFound_throwsException() {
        TimeSlotRequestDto dto = TimeSlotRequestDto.builder()
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(1))
                .isAvailable(false)
                .build();
        when(timeSlotRepository.findById("id-2")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> timeSlotService.update(dto, "id-2"));
    }

    @Test
    void deleteById_throwsUnsupportedOperationException() {
        assertThrows(UnsupportedOperationException.class, () -> timeSlotService.deleteById("id-1"));
    }
}

