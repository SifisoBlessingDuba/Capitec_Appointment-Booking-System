package abs.co.za.service;

import abs.co.za.dto.serviceDto.ServiceRequestDto;
import abs.co.za.dto.serviceDto.ServiceResponseDto;
import abs.co.za.repository.IServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServiceService implements IServiceService {

    private final IServiceRepository serviceRepository;

    @Autowired
    public ServiceService(IServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    @Override
    public ServiceResponseDto findById(String id) {
        return serviceRepository.findById(id)
                .map(this::mapToResponseDto)
                .orElse(null);
    }

    @Override
    public List<ServiceResponseDto> findAll() {
        return serviceRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }
    @Override
    public ServiceResponseDto save(ServiceRequestDto dto) {
        if (dto == null || dto.getName() == null || dto.getDescription() == null || dto.getRequirements() == null) {
            throw new IllegalArgumentException("All required fields must be provided.");
        }
        abs.co.za.domain.Service service = abs.co.za.domain.Service.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .requirements(dto.getRequirements())
                .build();
        abs.co.za.domain.Service savedService = serviceRepository.save(service);
        return mapToResponseDto(savedService);
    }

    private ServiceResponseDto mapToResponseDto(abs.co.za.domain.Service service) {
        return ServiceResponseDto.builder()
                .id(service.getID())
                .name(service.getName())
                .description(service.getDescription())
                .requirements(service.getRequirements())
                .build();
    }
}
