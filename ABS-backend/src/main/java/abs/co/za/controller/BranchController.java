package abs.co.za.controller;

import abs.co.za.dto.branchDto.BranchRequestDto;
import abs.co.za.dto.branchDto.BranchResponseDto;
import abs.co.za.service.BranchService;
import abs.co.za.service.IBranchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/branch")
public class BranchController {
    private final BranchService branchService;

    @Autowired
    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @GetMapping("/find-by/{id}")
    public BranchResponseDto findById(@PathVariable String id) {
        return branchService.findById(id);
    }

    @GetMapping("/find-all")
    public List<BranchResponseDto> findAll() {
        return branchService.findAll();
    }

    @PostMapping("/save")
    public BranchResponseDto save(@RequestBody BranchRequestDto dto) {
        return branchService.save(dto);
    }

    @PutMapping("/update/{id}")
    public BranchResponseDto update(@PathVariable String id, @RequestBody BranchRequestDto dto) {
        return branchService.update(dto);
    }

    @DeleteMapping("/delete/{id}")
    public void delete(@PathVariable String id) {
        branchService.deleteById(id);
    }
}
