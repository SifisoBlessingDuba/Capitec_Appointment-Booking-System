package abs.co.za.service;

import abs.co.za.dto.appointmentDto.AppointmentRequestDto;
import abs.co.za.dto.appointmentDto.AppointmentResponseDto;
import java.util.List;

public interface IAppointmentService {
    AppointmentResponseDto save(AppointmentRequestDto dto);
    
    AppointmentResponseDto update(String appointmentId, AppointmentRequestDto dto);
    AppointmentResponseDto findById(String id);
    List<AppointmentResponseDto> findAll();
    List<AppointmentResponseDto> findByUserId(String userId);
    
    void deleteById(String appointmentId);
}
