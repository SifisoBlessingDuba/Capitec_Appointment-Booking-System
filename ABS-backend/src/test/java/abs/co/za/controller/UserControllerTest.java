package abs.co.za.controller;

import abs.co.za.dto.userDto.UserRequestDto;
import abs.co.za.dto.userDto.UserResponseDto;
import abs.co.za.dto.userDto.UserLoginRequestDto;
import abs.co.za.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerTest {
    @Mock
    private UserService userService;
    @InjectMocks
    private UserController userController;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void create_returnsUserResponseDto() throws Exception {
        UserRequestDto request = new UserRequestDto();
        request.setFirstName("John");
        request.setEmail("john@example.com");
        UserResponseDto response = new UserResponseDto();
        response.setFirstName("John");
        response.setEmail("john@example.com");
        when(userService.save(any(UserRequestDto.class))).thenReturn(response);
        mockMvc.perform(post("/user/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void update_returnsUserResponseDto() throws Exception {
        UserRequestDto request = new UserRequestDto();
        request.setFirstName("Jane");
        request.setEmail("jane@example.com");
        UserResponseDto response = new UserResponseDto();
        response.setFirstName("Jane");
        response.setEmail("jane@example.com");
        when(userService.update(any(UserRequestDto.class))).thenReturn(response);
        mockMvc.perform(put("/user/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Jane"));
    }

    @Test
    void findById_returnsUserResponseDto() throws Exception {
        UserResponseDto response = new UserResponseDto();
        response.setFirstName("John");
        response.setEmail("john@example.com");
        when(userService.findById("id-1")).thenReturn(response);
        mockMvc.perform(get("/user/find-by/id-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void login_returnsUserResponseDto() throws Exception {
        UserLoginRequestDto request = new UserLoginRequestDto();
        request.setEmail("john@example.com");
        request.setPassword("pass");
        UserResponseDto response = new UserResponseDto();
        response.setFirstName("John");
        response.setEmail("john@example.com");
        when(userService.verifyLogin(any(UserLoginRequestDto.class))).thenReturn(response);
        mockMvc.perform(post("/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }
}
