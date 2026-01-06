package abs.co.za.service;

import abs.co.za.domain.*;
import abs.co.za.dto.appointmentDto.AppointmentRequestDto;
import abs.co.za.dto.appointmentDto.AppointmentResponseDto;
import abs.co.za.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AppointmentServiceTest {
    @Mock
    private IAppointmentRepository appointmentRepository;
    @Mock
    private ITimeSlotRepository timeSlotRepository;
    @Mock
    private IUserRepository userRepository;
    @Mock
    private IBranchRepository branchRepository;
    @Mock
    private IServiceRepository serviceRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_validDto_returnsResponseDto() {
        AppointmentRequestDto dto = AppointmentRequestDto.builder()
                .userId("user-1")
                .branchId("branch-1")
                .serviceId("service-1")
                .timeSlotId("slot-1")
                .reason("Consultation")
                .build();
        User user = User.builder().uuid("user-1").build();
        Branch branch = Branch.builder().branchID("branch-1").build();
        Service service = Service.builder().ID("service-1").build();
        TimeSlot timeSlot = TimeSlot.builder().id("slot-1").isAvailable(true).build();
        Appointment appointment = Appointment.builder()
                .ID("appt-1")
                .user(user)
                .branch(branch)
                .service(service)
                .timeSlot(timeSlot)
                .reason(dto.getReason())
                .createdAt(LocalDateTime.now())
                .build();
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(branchRepository.findById("branch-1")).thenReturn(Optional.of(branch));
        when(serviceRepository.findById("service-1")).thenReturn(Optional.of(service));
        when(timeSlotRepository.findByIdAndIsAvailableTrue("slot-1")).thenReturn(Optional.of(timeSlot));
        when(appointmentRepository.existsByTimeSlot(timeSlot)).thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);
        AppointmentResponseDto response = appointmentService.save(dto);
        assertNotNull(response);
        assertEquals("user-1", response.getUserId());
        assertEquals("branch-1", response.getBranchId());
        assertEquals("service-1", response.getServiceId());
        assertEquals("slot-1", response.getTimeSlotId());
        assertEquals("Consultation", response.getReason());
    }

    @Test
    void save_missingFields_throwsException() {
        AppointmentRequestDto dto = AppointmentRequestDto.builder().build();
        assertThrows(IllegalArgumentException.class, () -> appointmentService.save(dto));
    }

    @Test
    void findById_existing_returnsResponseDto() {
        Appointment appointment = Appointment.builder()
                .ID("appt-1")
                .user(User.builder().uuid("user-1").build())
                .branch(Branch.builder().branchID("branch-1").build())
                .service(Service.builder().ID("service-1").build())
                .timeSlot(TimeSlot.builder().id("slot-1").build())
                .reason("Consultation")
                .createdAt(LocalDateTime.now())
                .build();
        when(appointmentRepository.findById("appt-1")).thenReturn(Optional.of(appointment));
        AppointmentResponseDto response = appointmentService.findById("appt-1");
        assertNotNull(response);
        assertEquals("appt-1", response.getId());
    }

    @Test
    void findById_notFound_returnsNull() {
        when(appointmentRepository.findById("appt-2")).thenReturn(Optional.empty());
        AppointmentResponseDto response = appointmentService.findById("appt-2");
        assertNull(response);
    }

    @Test
    void findAll_returnsListOfResponseDto() {
        Appointment appointment = Appointment.builder()
                .ID("appt-1")
                .user(User.builder().uuid("user-1").build())
                .branch(Branch.builder().branchID("branch-1").build())
                .service(Service.builder().ID("service-1").build())
                .timeSlot(TimeSlot.builder().id("slot-1").build())
                .reason("Consultation")
                .createdAt(LocalDateTime.now())
                .build();
        when(appointmentRepository.findAll()).thenReturn(List.of(appointment));
        List<AppointmentResponseDto> result = appointmentService.findAll();
        assertEquals(1, result.size());
        assertEquals("appt-1", result.get(0).getId());
    }

    @Test
    void update_missingFields_throwsException() {
        AppointmentRequestDto dto = AppointmentRequestDto.builder().build();
        assertThrows(IllegalArgumentException.class, () -> appointmentService.update(dto));
    }
}

