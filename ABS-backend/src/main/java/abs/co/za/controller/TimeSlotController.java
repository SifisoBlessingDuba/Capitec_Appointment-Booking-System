package abs.co.za.controller;

import abs.co.za.dto.timeSlotDto.TimeSlotRequestDto;
import abs.co.za.dto.timeSlotDto.TimeSlotResponseDto;
import abs.co.za.service.ITimeSlotService;
import abs.co.za.service.TimeSlotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/timeslot")
public class TimeSlotController {
    private final TimeSlotService timeSlotService;

    @Autowired
    public TimeSlotController(TimeSlotService timeSlotService) {
        this.timeSlotService = timeSlotService;
    }

    @GetMapping("/find-by/{id}")
    public TimeSlotResponseDto findById(@PathVariable String id) {
        return timeSlotService.findById(id);
    }

    @GetMapping("/find-all")
    public List<TimeSlotResponseDto> findAll() {
        return timeSlotService.findAll();
    }

    @PostMapping("/save")
    public TimeSlotResponseDto save(@RequestBody TimeSlotRequestDto dto) {
        return timeSlotService.save(dto);
    }

    @PutMapping("/update/{id}")
    public TimeSlotResponseDto update(@PathVariable String id, @RequestBody TimeSlotRequestDto dto) {
        return timeSlotService.update(dto, id);
    }

    @DeleteMapping("/delete/{id}")
    public void delete(@PathVariable String id) {
        timeSlotService.deleteById(id);
    }

    @GetMapping("/branch/{branchId}")
    public List<TimeSlotResponseDto> findByBranch(@PathVariable String branchId) {
        return timeSlotService.findByBranchId(branchId);
    }

    @GetMapping("/branch/{branchId}/available")
    public List<TimeSlotResponseDto> getAvailableTimeSlotsForBranch(
            @PathVariable String branchId,
            @RequestParam(defaultValue = "20") int daysAhead) {
        return timeSlotService.getAvailableTimeSlotsForBranch(branchId, daysAhead);
    }
}
