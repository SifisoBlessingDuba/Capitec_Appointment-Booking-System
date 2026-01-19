package abs.co.za.service;

import abs.co.za.dto.appointmentDto.AppointmentRequestDto;
import abs.co.za.dto.appointmentDto.AppointmentResponseDto;
import java.util.List;

public interface IAppointmentService {
    AppointmentResponseDto save(AppointmentRequestDto dto);
    // Update based on appointmentId (path) and dto containing the new timeslotId (or start/end to create one)
    AppointmentResponseDto update(String appointmentId, AppointmentRequestDto dto);
    AppointmentResponseDto findById(String id);
    List<AppointmentResponseDto> findAll();
    List<AppointmentResponseDto> findByUserId(String userId);
    // Delete an appointment and free its timeslot
    void delete(String appointmentId);
}
