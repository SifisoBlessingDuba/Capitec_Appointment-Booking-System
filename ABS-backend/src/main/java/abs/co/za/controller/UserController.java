package abs.co.za.controller;

import abs.co.za.dto.userDto.UserRequestDto;
import abs.co.za.dto.userDto.UserResponseDto;
import abs.co.za.dto.userDto.UserLoginRequestDto;
import abs.co.za.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/create")
    public UserResponseDto create(@RequestBody UserRequestDto userRequestDto) {
            return userService.save(userRequestDto);
    }

    @PutMapping("/update")
    public UserResponseDto update(@RequestBody UserRequestDto userRequestDto) {
            return userService.update(userRequestDto);
    }

    @GetMapping("/find-by/{id}")
    public UserResponseDto findById(@PathVariable String id) {
        return userService.findById(id);
    }

    @PostMapping("/login")
    public UserResponseDto login(@RequestBody UserLoginRequestDto loginRequestDto) {
        return userService.verifyLogin(loginRequestDto);
    }
}
