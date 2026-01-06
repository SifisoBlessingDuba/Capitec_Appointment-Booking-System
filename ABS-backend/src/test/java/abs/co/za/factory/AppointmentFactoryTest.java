package abs.co.za.factory;

import abs.co.za.domain.*;
import abs.co.za.dto.appointmentDto.AppointmentRequestDto;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentFactoryTest {

    @Test
    void create_validDto_createsAppointment() {
        // Arrange
        User user = User.builder().uuid("user-1").build();
        Branch branch = Branch.builder().branchID("branch-1").build();
        Service service = Service.builder().ID("service-1").build();
        TimeSlot timeSlot = TimeSlot.builder()
                .id("slot-1")
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(1))
                .isAvailable(true)
                .branch(branch)
                .build();
        AppointmentRequestDto dto = AppointmentRequestDto.builder()
                .userId(user.getUuid())
                .branchId(branch.getBranchID())
                .serviceId(service.getID())
                .timeSlotId(timeSlot.getId())
                .reason("Open an account")
                .build();

        // Act
        Appointment appointment = AppointmentFactory.create(dto, user, branch, service, timeSlot);

        // Assert
        assertNotNull(appointment);
        assertEquals(user, appointment.getUser());
        assertEquals(branch, appointment.getBranch());
        assertEquals(service, appointment.getService());
        assertEquals(timeSlot, appointment.getTimeSlot());
        assertEquals(dto.getReason(), appointment.getReason());
        assertNotNull(appointment.getCreatedAt());
    }

    @Test
    void create_emptyReason_returnsNull() {
        User user = User.builder().uuid("user-1").build();
        Branch branch = Branch.builder().branchID("branch-1").build();
        Service service = Service.builder().ID("service-1").build();
        TimeSlot timeSlot = TimeSlot.builder()
                .id("slot-1")
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(1))
                .isAvailable(true)
                .branch(branch)
                .build();
        AppointmentRequestDto dto = AppointmentRequestDto.builder()
                .userId(user.getUuid())
                .branchId(branch.getBranchID())
                .serviceId(service.getID())
                .timeSlotId(timeSlot.getId())
                .reason("")
                .build();
        assertNull(AppointmentFactory.create(dto, user, branch, service, timeSlot));
    }

    @Test
    void create_nullReason_returnsNull() {
        User user = User.builder().uuid("user-1").build();
        Branch branch = Branch.builder().branchID("branch-1").build();
        Service service = Service.builder().ID("service-1").build();
        TimeSlot timeSlot = TimeSlot.builder()
                .id("slot-1")
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(1))
                .isAvailable(true)
                .branch(branch)
                .build();
        AppointmentRequestDto dto = AppointmentRequestDto.builder()
                .userId(user.getUuid())
                .branchId(branch.getBranchID())
                .serviceId(service.getID())
                .timeSlotId(timeSlot.getId())
                .reason(null)
                .build();
        assertNull(AppointmentFactory.create(dto, user, branch, service, timeSlot));
    }
}
