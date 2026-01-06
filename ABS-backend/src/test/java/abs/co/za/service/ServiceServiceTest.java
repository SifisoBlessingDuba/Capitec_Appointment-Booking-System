package abs.co.za.service;

import abs.co.za.domain.Service;
import abs.co.za.dto.serviceDto.ServiceResponseDto;
import abs.co.za.repository.IServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ServiceServiceTest {
    @Mock
    private IServiceRepository serviceRepository;

    @InjectMocks
    private ServiceService serviceService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void findById_existing_returnsResponseDto() {
        Service service = Service.builder()
                .ID("id-1")
                .name("Credit")
                .description("Credit services")
                .requirements(List.of("ID"))
                .build();
        when(serviceRepository.findById("id-1")).thenReturn(Optional.of(service));
        ServiceResponseDto response = serviceService.findById("id-1");
        assertNotNull(response);
        assertEquals("id-1", response.getId());
    }

    @Test
    void findById_notFound_returnsNull() {
        when(serviceRepository.findById("id-2")).thenReturn(Optional.empty());
        ServiceResponseDto response = serviceService.findById("id-2");
        assertNull(response);
    }

    @Test
    void findAll_returnsListOfResponseDto() {
        Service service = Service.builder()
                .ID("id-1")
                .name("Credit")
                .description("Credit services")
                .requirements(List.of("ID"))
                .build();
        when(serviceRepository.findAll()).thenReturn(List.of(service));
        List<ServiceResponseDto> result = serviceService.findAll();
        assertEquals(1, result.size());
        assertEquals("id-1", result.get(0).getId());
    }
}
