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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AppointmentServiceTest {

    @Mock private IAppointmentRepository appointmentRepository;
    @Mock private ITimeSlotRepository timeSlotRepository;
    @Mock private IUserRepository userRepository;
    @Mock private IBranchRepository branchRepository;
    @Mock private IServiceRepository serviceRepository;
    @Mock private EmailService emailService;

    @InjectMocks
    private AppointmentService appointmentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ── save ─────────────────────────────────────────────────────────────────

    @Test
    void save_validDto_returnsResponseDto() {
        // Arrange
        LocalDateTime futureStart = LocalDateTime.now().plusHours(2);
        LocalDateTime futureEnd   = futureStart.plusMinutes(30);
        AppointmentRequestDto dto = AppointmentRequestDto.builder()
                .userId("user-1").branchId("branch-1").serviceId("service-1")
                .timeSlotId("slot-1").reason("Consultation").build();
        User user     = User.builder().uuid("user-1").email("u@x.com").firstName("U").build();
        Branch branch = Branch.builder().branchName("HQ").build();
        Service svc   = Service.builder().ID("service-1").build();
        TimeSlot slot = TimeSlot.builder()
                .id("slot-1").startTime(futureStart).endTime(futureEnd).isAvailable(true).build();
        Appointment saved = Appointment.builder()
                .ID("appt-1").user(user).branch(branch).service(svc).timeSlot(slot)
                .reason("Consultation").createdAt(LocalDateTime.now()).build();
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(branchRepository.findById("branch-1")).thenReturn(Optional.of(branch));
        when(serviceRepository.findById("service-1")).thenReturn(Optional.of(svc));
        when(timeSlotRepository.findById("slot-1")).thenReturn(Optional.of(slot));
        when(timeSlotRepository.save(any(TimeSlot.class))).thenReturn(slot);
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(saved);
        doNothing().when(emailService).sendBookingConfirmation(
                anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());

        // Act
        AppointmentResponseDto response = appointmentService.save(dto);

        // Assert
        assertNotNull(response);
        assertEquals("appt-1", response.getId());
        assertEquals("user-1", response.getUserId());
        assertEquals("Consultation", response.getReason());
    }

    @Test
    void save_missingUserId_throwsIllegalArgumentException() {
        // Arrange
        AppointmentRequestDto dto = AppointmentRequestDto.builder()
                .branchId("branch-1").serviceId("service-1")
                .timeSlotId("slot-1").reason("Consultation").build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> appointmentService.save(dto));
    }

    @Test
    void save_timeSlotUnavailable_throwsIllegalStateException() {
        // Arrange
        LocalDateTime futureStart = LocalDateTime.now().plusHours(2);
        AppointmentRequestDto dto = AppointmentRequestDto.builder()
                .userId("user-1").branchId("branch-1").serviceId("service-1")
                .timeSlotId("slot-1").reason("Consultation").build();
        User user     = User.builder().uuid("user-1").build();
        Branch branch = Branch.builder().build();
        Service svc   = Service.builder().ID("service-1").build();
        TimeSlot slot = TimeSlot.builder()
                .id("slot-1").startTime(futureStart).endTime(futureStart.plusMinutes(30))
                .isAvailable(false).build();
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(branchRepository.findById("branch-1")).thenReturn(Optional.of(branch));
        when(serviceRepository.findById("service-1")).thenReturn(Optional.of(svc));
        when(timeSlotRepository.findById("slot-1")).thenReturn(Optional.of(slot));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> appointmentService.save(dto));
    }

    @Test
    void save_timeSlotInPast_throwsIllegalArgumentException() {
        // Arrange
        LocalDateTime pastStart = LocalDateTime.now().minusHours(1);
        AppointmentRequestDto dto = AppointmentRequestDto.builder()
                .userId("user-1").branchId("branch-1").serviceId("service-1")
                .timeSlotId("slot-1").reason("Consultation").build();
        User user     = User.builder().uuid("user-1").build();
        Branch branch = Branch.builder().build();
        Service svc   = Service.builder().ID("service-1").build();
        TimeSlot slot = TimeSlot.builder()
                .id("slot-1").startTime(pastStart).endTime(pastStart.plusMinutes(30))
                .isAvailable(true).build();
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(branchRepository.findById("branch-1")).thenReturn(Optional.of(branch));
        when(serviceRepository.findById("service-1")).thenReturn(Optional.of(svc));
        when(timeSlotRepository.findById("slot-1")).thenReturn(Optional.of(slot));
        when(timeSlotRepository.save(any(TimeSlot.class))).thenReturn(slot);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> appointmentService.save(dto));
    }

    // ── findById ──────────────────────────────────────────────────────────────

    @Test
    void findById_existing_returnsResponseDto() {
        // Arrange
        TimeSlot slot = TimeSlot.builder().id("slot-1")
                .startTime(LocalDateTime.now()).endTime(LocalDateTime.now().plusMinutes(30)).build();
        Appointment appt = Appointment.builder()
                .ID("appt-1")
                .user(User.builder().uuid("user-1").build())
                .branch(Branch.builder().branchID("branch-1").build())
                .service(Service.builder().ID("service-1").build())
                .timeSlot(slot).reason("Consultation").createdAt(LocalDateTime.now()).build();
        when(appointmentRepository.findById("appt-1")).thenReturn(Optional.of(appt));

        // Act
        AppointmentResponseDto response = appointmentService.findById("appt-1");

        // Assert
        assertNotNull(response);
        assertEquals("appt-1", response.getId());
    }

    @Test
    void findById_notFound_returnsNull() {
        // Arrange
        when(appointmentRepository.findById("missing")).thenReturn(Optional.empty());

        // Act
        AppointmentResponseDto response = appointmentService.findById("missing");

        // Assert
        assertNull(response);
    }

    // ── findAll ───────────────────────────────────────────────────────────────

    @Test
    void findAll_returnsAllAppointments() {
        // Arrange
        TimeSlot slot = TimeSlot.builder().id("slot-1")
                .startTime(LocalDateTime.now()).endTime(LocalDateTime.now().plusMinutes(30)).build();
        Appointment appt = Appointment.builder()
                .ID("appt-1")
                .user(User.builder().uuid("user-1").build())
                .branch(Branch.builder().branchID("branch-1").build())
                .service(Service.builder().ID("service-1").build())
                .timeSlot(slot).reason("Test").createdAt(LocalDateTime.now()).build();
        when(appointmentRepository.findAll()).thenReturn(List.of(appt));

        // Act
        List<AppointmentResponseDto> result = appointmentService.findAll();

        // Assert
        assertEquals(1, result.size());
        assertEquals("appt-1", result.get(0).getId());
    }

    // ── findByUserId ──────────────────────────────────────────────────────────

    @Test
    void findByUserId_returnsUserAppointments() {
        // Arrange
        TimeSlot slot = TimeSlot.builder().id("slot-1")
                .startTime(LocalDateTime.now()).endTime(LocalDateTime.now().plusMinutes(30)).build();
        Appointment appt = Appointment.builder()
                .ID("appt-1")
                .user(User.builder().uuid("user-1").build())
                .branch(Branch.builder().branchID("branch-1").build())
                .service(Service.builder().ID("service-1").build())
                .timeSlot(slot).reason("Test").createdAt(LocalDateTime.now()).build();
        when(appointmentRepository.findByUser_Uuid("user-1")).thenReturn(List.of(appt));

        // Act
        List<AppointmentResponseDto> result = appointmentService.findByUserId("user-1");

        // Assert
        assertEquals(1, result.size());
        assertEquals("user-1", result.get(0).getUserId());
    }

    // ── update ────────────────────────────────────────────────────────────────

    @Test
    void update_notFound_throwsIllegalArgumentException() {
        // Arrange
        AppointmentRequestDto dto = AppointmentRequestDto.builder().build();
        when(appointmentRepository.findById("missing")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> appointmentService.update("missing", dto));
    }

    @Test
    void update_keepingSameTimeSlot_succeeds() {
        // Arrange
        LocalDateTime futureStart = LocalDateTime.now().plusHours(3);
        TimeSlot existingSlot = TimeSlot.builder()
                .id("slot-1").startTime(futureStart).endTime(futureStart.plusMinutes(30))
                .isAvailable(false).build();
        Appointment existing = Appointment.builder()
                .ID("appt-1")
                .user(User.builder().uuid("user-1").build())
                .branch(Branch.builder().branchID("branch-1").build())
                .service(Service.builder().ID("service-1").build())
                .timeSlot(existingSlot).reason("Old reason").createdAt(LocalDateTime.now()).build();
        AppointmentRequestDto dto = AppointmentRequestDto.builder()
                .timeSlotId("slot-1").reason("Updated reason").build();
        when(appointmentRepository.findById("appt-1")).thenReturn(Optional.of(existing));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(existing);

        // Act
        AppointmentResponseDto response = appointmentService.update("appt-1", dto);

        // Assert
        assertNotNull(response);
        verify(timeSlotRepository, never()).findByIdAndIsAvailableTrue(anyString());
    }

    @Test
    void update_changingBranchAndService_updatesFields() {
        // Arrange
        LocalDateTime futureStart = LocalDateTime.now().plusHours(3);
        TimeSlot slot = TimeSlot.builder()
                .id("slot-1").startTime(futureStart).endTime(futureStart.plusMinutes(30))
                .isAvailable(false).build();
        Branch oldBranch = Branch.builder().branchID("branch-1").build();
        Branch newBranch = Branch.builder().branchID("branch-2").build();
        Service newSvc   = Service.builder().ID("service-2").build();
        Appointment existing = Appointment.builder()
                .ID("appt-1")
                .user(User.builder().uuid("user-1").build())
                .branch(oldBranch).service(Service.builder().ID("service-1").build())
                .timeSlot(slot).reason("Old").createdAt(LocalDateTime.now()).build();
        AppointmentRequestDto dto = AppointmentRequestDto.builder()
                .timeSlotId("slot-1").branchId("branch-2").serviceId("service-2").reason("New reason").build();
        when(appointmentRepository.findById("appt-1")).thenReturn(Optional.of(existing));
        when(branchRepository.findById("branch-2")).thenReturn(Optional.of(newBranch));
        when(serviceRepository.findById("service-2")).thenReturn(Optional.of(newSvc));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(existing);

        // Act
        AppointmentResponseDto response = appointmentService.update("appt-1", dto);

        // Assert
        assertNotNull(response);
        verify(branchRepository).findById("branch-2");
        verify(serviceRepository).findById("service-2");
    }

    @Test
    void update_changingTimeSlot_freesOldSlot() {
        // Arrange
        LocalDateTime futureStart = LocalDateTime.now().plusHours(3);
        TimeSlot oldSlot = TimeSlot.builder()
                .id("slot-1").startTime(futureStart).endTime(futureStart.plusMinutes(30))
                .isAvailable(false).build();
        TimeSlot newSlot = TimeSlot.builder()
                .id("slot-2").startTime(futureStart.plusHours(1)).endTime(futureStart.plusHours(1).plusMinutes(30))
                .isAvailable(true).build();
        Appointment existing = Appointment.builder()
                .ID("appt-1")
                .user(User.builder().uuid("user-1").build())
                .branch(Branch.builder().branchID("branch-1").build())
                .service(Service.builder().ID("service-1").build())
                .timeSlot(oldSlot).reason("Old").createdAt(LocalDateTime.now()).build();
        AppointmentRequestDto dto = AppointmentRequestDto.builder()
                .timeSlotId("slot-2").reason("Updated").build();
        when(appointmentRepository.findById("appt-1")).thenReturn(Optional.of(existing));
        when(timeSlotRepository.findByIdAndIsAvailableTrue("slot-2")).thenReturn(Optional.of(newSlot));
        when(timeSlotRepository.save(any(TimeSlot.class))).thenReturn(newSlot);
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(existing);

        // Act
        appointmentService.update("appt-1", dto);

        // Assert — old slot freed, new slot marked unavailable
        verify(timeSlotRepository, atLeastOnce()).save(any(TimeSlot.class));
        assertTrue(oldSlot.isAvailable());
    }

    // ── deleteById ────────────────────────────────────────────────────────────

    @Test
    void deleteById_notFound_throwsIllegalArgumentException() {
        // Arrange
        when(appointmentRepository.findById("missing")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> appointmentService.deleteById("missing"));
    }

    @Test
    void deleteById_validAppointment_restoresTimeSlotAndSendsCancellationEmail() {
        // Arrange
        LocalDateTime slotStart = LocalDateTime.now().plusHours(1);
        TimeSlot slot = TimeSlot.builder()
                .id("slot-1").startTime(slotStart).endTime(slotStart.plusMinutes(30))
                .isAvailable(false).build();
        User user   = User.builder().uuid("user-1").email("u@x.com").firstName("U").build();
        Branch branch = Branch.builder().branchID("branch-1").branchName("HQ").build();
        Appointment appt = Appointment.builder()
                .ID("appt-1").user(user).branch(branch)
                .service(Service.builder().ID("service-1").build())
                .timeSlot(slot).reason("Consultation").createdAt(LocalDateTime.now()).build();
        when(appointmentRepository.findById("appt-1")).thenReturn(Optional.of(appt));
        when(timeSlotRepository.save(any(TimeSlot.class))).thenReturn(slot);
        doNothing().when(appointmentRepository).deleteById("appt-1");
        doNothing().when(emailService).sendBookingCancellation(anyString(), anyString(), anyString(), anyString());

        // Act
        appointmentService.deleteById("appt-1");

        // Assert
        assertTrue(slot.isAvailable());
        verify(appointmentRepository).deleteById("appt-1");
        verify(emailService).sendBookingCancellation(eq("u@x.com"), eq("U"), eq("HQ"), anyString());
    }
}
