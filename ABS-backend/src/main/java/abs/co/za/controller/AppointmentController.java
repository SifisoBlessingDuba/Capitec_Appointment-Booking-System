package abs.co.za.controller;

import abs.co.za.dto.appointmentDto.AppointmentRequestDto;
import abs.co.za.dto.appointmentDto.AppointmentResponseDto;
import abs.co.za.service.IAppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    private final IAppointmentService appointmentService;

    @Autowired
    public AppointmentController(IAppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping("/save")
    public ResponseEntity<AppointmentResponseDto> save(@Valid @RequestBody AppointmentRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appointmentService.save(dto));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<AppointmentResponseDto> update(@PathVariable String id, @Valid @RequestBody AppointmentRequestDto dto) {
        return ResponseEntity.ok(appointmentService.update(id, dto));
    }

    @GetMapping("/find-by/{id}")
    public ResponseEntity<AppointmentResponseDto> findById(@PathVariable String id) {
        AppointmentResponseDto result = appointmentService.findById(id);
        return result != null ? ResponseEntity.ok(result) : ResponseEntity.notFound().build();
    }

    @GetMapping("/find-all")
    public List<AppointmentResponseDto> findAll() {
        return appointmentService.findAll();
    }

    @DeleteMapping("/delete-by/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable String id) {
        appointmentService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    public List<AppointmentResponseDto> findByUserId(@PathVariable String userId) {
        return appointmentService.findByUserId(userId);
    }
}
