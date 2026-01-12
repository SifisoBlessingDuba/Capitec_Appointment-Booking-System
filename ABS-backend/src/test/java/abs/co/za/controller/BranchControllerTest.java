package abs.co.za.controller;

import abs.co.za.dto.branchDto.BranchRequestDto;
import abs.co.za.dto.branchDto.BranchResponseDto;
import abs.co.za.service.BranchService;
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

class BranchControllerTest {
    @Mock
    private BranchService branchService;
    @InjectMocks
    private BranchController branchController;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(branchController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void findById_returnsBranchResponseDto() throws Exception {
        BranchResponseDto response = BranchResponseDto.builder().branchId("id-1").branchName("Main Branch").build();
        when(branchService.findById("id-1")).thenReturn(response);
        mockMvc.perform(get("/branch/find-by/id-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.branchId").value("id-1"));
    }

    @Test
    void findAll_returnsListOfBranchResponseDto() throws Exception {
        BranchResponseDto response = BranchResponseDto.builder().branchId("id-1").branchName("Main Branch").build();
        when(branchService.findAll()).thenReturn(List.of(response));
        mockMvc.perform(get("/branch/find-all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].branchId").value("id-1"));
    }

    @Test
    void save_returnsBranchResponseDto() throws Exception {
        BranchRequestDto request = BranchRequestDto.builder().branchName("Main Branch").address("123 Main St").phoneNumber("0123456789").build();
        BranchResponseDto response = BranchResponseDto.builder().branchId("id-1").branchName("Main Branch").build();
        when(branchService.save(any(BranchRequestDto.class))).thenReturn(response);
        mockMvc.perform(post("/branch/save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.branchId").value("id-1"));
    }
}

