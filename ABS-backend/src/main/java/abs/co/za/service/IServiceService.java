package abs.co.za.service;

import abs.co.za.dto.serviceDto.ServiceRequestDto;
import abs.co.za.dto.serviceDto.ServiceResponseDto;

import java.util.List;

public interface IServiceService {
    ServiceResponseDto findById(String id);
    List<ServiceResponseDto> findAll();
    ServiceResponseDto save(ServiceRequestDto dto);
}
