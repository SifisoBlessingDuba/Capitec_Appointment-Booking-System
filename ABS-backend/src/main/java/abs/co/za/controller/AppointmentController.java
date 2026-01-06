package abs.co.za.controller;

import abs.co.za.dto.appointmentDto.AppointmentRequestDto;
import abs.co.za.dto.appointmentDto.AppointmentResponseDto;
import abs.co.za.service.AppointmentService;
import abs.co.za.service.IAppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {
    private final AppointmentService appointmentService;

    @Autowired
    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping("/save")
    public AppointmentResponseDto save(@Valid @RequestBody AppointmentRequestDto dto) {
        return appointmentService.save(dto);
    }

    @PutMapping("/update/{id}")
    public AppointmentResponseDto update(@PathVariable String id, @Valid @RequestBody AppointmentRequestDto dto) {
        dto.setTimeSlotId(id); // Ensure ID is set for update
        return appointmentService.update(dto);
    }

    @GetMapping("/find-by/{id}")
    public AppointmentResponseDto findById(@PathVariable String id) {
        return appointmentService.findById(id);
    }

    @GetMapping("/find-all")
    public List<AppointmentResponseDto> findAll() {
        return appointmentService.findAll();
    }

    @DeleteMapping("/delete-by/{id}")
    public void delete(@PathVariable String id) {
        throw new UnsupportedOperationException("Delete not implemented");
    }

    @GetMapping("/user/{userId}")
    public List<AppointmentResponseDto> findByUserId(@PathVariable String userId) {
        return appointmentService.findByUserId(userId);
    }
}
