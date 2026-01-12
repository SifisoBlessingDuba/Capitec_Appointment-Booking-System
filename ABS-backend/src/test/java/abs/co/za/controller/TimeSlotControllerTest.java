package abs.co.za.controller;

import abs.co.za.dto.timeSlotDto.TimeSlotRequestDto;
import abs.co.za.dto.timeSlotDto.TimeSlotResponseDto;
import abs.co.za.service.TimeSlotService;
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

class TimeSlotControllerTest {
    @Mock
    private TimeSlotService timeSlotService;
    @InjectMocks
    private TimeSlotController timeSlotController;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(timeSlotController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void findById_returnsTimeSlotResponseDto() throws Exception {
        TimeSlotResponseDto response = TimeSlotResponseDto.builder().id("id-1").build();
        when(timeSlotService.findById("id-1")).thenReturn(response);
        mockMvc.perform(get("/timeslot/find-by/id-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("id-1"));
    }

    @Test
    void findAll_returnsListOfTimeSlotResponseDto() throws Exception {
        TimeSlotResponseDto response = TimeSlotResponseDto.builder().id("id-1").build();
        when(timeSlotService.findAll()).thenReturn(List.of(response));
        mockMvc.perform(get("/timeslot/find-all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("id-1"));
    }

    @Test
    void save_returnsTimeSlotResponseDto() throws Exception {
        TimeSlotRequestDto request = TimeSlotRequestDto.builder().build();
        TimeSlotResponseDto response = TimeSlotResponseDto.builder().id("id-1").build();
        when(timeSlotService.save(any(TimeSlotRequestDto.class))).thenReturn(response);
        mockMvc.perform(post("/timeslot/save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("id-1"));
    }
}

