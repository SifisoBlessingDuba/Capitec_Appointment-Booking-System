package abs.co.za.factory;

import abs.co.za.domain.Appointment;
import abs.co.za.domain.User;
import abs.co.za.domain.Branch;
import abs.co.za.domain.Service;
import abs.co.za.domain.TimeSlot;
import abs.co.za.dto.appointmentDto.AppointmentRequestDto;
import abs.co.za.util.Helper;
import java.time.LocalDateTime;
import java.util.UUID;

public class AppointmentFactory {
    public static Appointment create(AppointmentRequestDto dto, User user, Branch branch, Service service, TimeSlot timeSlot) {
        if (Helper.isNullOrEmpty(dto.getReason())) {
            return null;
        }
        return Appointment.builder()
                .ID(UUID.randomUUID().toString())
                .reason(dto.getReason())
                .createdAt(LocalDateTime.now())
                .user(user)
                .branch(branch)
                .service(service)
                .timeSlot(timeSlot)
                .build();
    }
}
