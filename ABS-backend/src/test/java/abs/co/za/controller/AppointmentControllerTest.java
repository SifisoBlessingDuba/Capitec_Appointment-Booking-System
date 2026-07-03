package abs.co.za.controller;

import abs.co.za.dto.appointmentDto.AppointmentRequestDto;
import abs.co.za.dto.appointmentDto.AppointmentResponseDto;
import abs.co.za.service.AppointmentService;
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

class AppointmentControllerTest {
    @Mock
    private AppointmentService appointmentService;
    @InjectMocks
    private AppointmentController appointmentController;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(appointmentController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void save_returnsAppointmentResponseDto() throws Exception {
        AppointmentRequestDto request = AppointmentRequestDto.builder().reason("Consultation").build();
        AppointmentResponseDto response = AppointmentResponseDto.builder().reason("Consultation").build();
        when(appointmentService.save(any(AppointmentRequestDto.class))).thenReturn(response);
        mockMvc.perform(post("/appointment/save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reason").value("Consultation"));
    }

    @Test
    void findById_returnsAppointmentResponseDto() throws Exception {
        AppointmentResponseDto response = AppointmentResponseDto.builder().reason("Consultation").build();
        when(appointmentService.findById("id-1")).thenReturn(response);
        mockMvc.perform(get("/appointment/find-by/id-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reason").value("Consultation"));
    }

    @Test
    void findAll_returnsListOfAppointmentResponseDto() throws Exception {
        AppointmentResponseDto response = AppointmentResponseDto.builder().reason("Consultation").build();
        when(appointmentService.findAll()).thenReturn(List.of(response));
        mockMvc.perform(get("/appointment/find-all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reason").value("Consultation"));
    }
}

