package abs.co.za.controller;

import abs.co.za.dto.serviceDto.ServiceRequestDto;
import abs.co.za.dto.serviceDto.ServiceResponseDto;
import abs.co.za.service.IServiceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ServiceControllerTest {
    @Mock
    private IServiceService serviceService;
    @InjectMocks
    private ServiceController serviceController;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(serviceController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void findById_returnsServiceResponseDto() throws Exception {
        ServiceResponseDto response = ServiceResponseDto.builder().id("id-1").name("Transact").build();
        when(serviceService.findById("id-1")).thenReturn(response);
        mockMvc.perform(get("/service/find-by/id-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("id-1"));
    }

    @Test
    void findAll_returnsListOfServiceResponseDto() throws Exception {
        ServiceResponseDto response = ServiceResponseDto.builder().id("id-1").name("Transact").build();
        when(serviceService.findAll()).thenReturn(List.of(response));
        mockMvc.perform(get("/service/find-all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("id-1"));
    }

    @Test
    void save_returnsServiceResponseDto() throws Exception {
        ServiceRequestDto request = ServiceRequestDto.builder().name("Transact").description("desc").build();
        ServiceResponseDto response = ServiceResponseDto.builder().id("id-1").name("Transact").build();
        when(serviceService.save(any(ServiceRequestDto.class))).thenReturn(response);
        mockMvc.perform(post("/service/save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("id-1"));
    }
}

