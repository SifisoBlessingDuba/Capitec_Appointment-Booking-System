package abs.co.za.controller;

import abs.co.za.dto.serviceDto.ServiceRequestDto;
import abs.co.za.dto.serviceDto.ServiceResponseDto;
import abs.co.za.service.IServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/service")
public class ServiceController {

    private final IServiceService serviceService;

    @Autowired
    public ServiceController(IServiceService serviceService) {
        this.serviceService = serviceService;
    }

    @GetMapping("/find-by/{id}")
    public ServiceResponseDto findById(@PathVariable String id) {
        return serviceService.findById(id);
    }

    @GetMapping("/find-all")
    public List<ServiceResponseDto> findAll() {
        return serviceService.findAll();
    }

    @PostMapping("/save")
    public ServiceResponseDto save(@RequestBody ServiceRequestDto dto) {
        return serviceService.save(dto);
    }
//
//    @PutMapping("/update/{id}")
//    public ServiceResponseDto update(@PathVariable String id, @RequestBody ServiceRequestDto dto) {
//        return serviceService.update(dto, id);
//    }
//
//    @DeleteMapping("/delete/{id}")
//    public void delete(@PathVariable String id) {
//        serviceService.deleteById(id);
//    }
}
