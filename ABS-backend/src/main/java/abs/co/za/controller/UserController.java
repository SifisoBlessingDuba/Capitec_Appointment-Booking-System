package abs.co.za.controller;

import abs.co.za.dto.userDto.UserRequestDto;
import abs.co.za.dto.userDto.UserResponseDto;
import abs.co.za.dto.userDto.LoginRequestDto;
import abs.co.za.dto.userDto.EmailRequestDto;
import abs.co.za.dto.userDto.ResetPasswordRequestDto;
import abs.co.za.service.UserService;
import abs.co.za.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Autowired
    public UserController(UserService userService, AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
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
    public ResponseEntity<?> login(@RequestBody LoginRequestDto loginRequestDto) {
        try {
            try { userService.migratePlainPasswordIfNeeded(loginRequestDto.getEmail(), loginRequestDto.getPassword()); } catch (Exception ignored) {}
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDto.getEmail(), loginRequestDto.getPassword())
            );
            String token = jwtUtil.generateToken(loginRequestDto.getEmail());
            UserResponseDto user = userService.findByEmail(loginRequestDto.getEmail());
            return ResponseEntity.ok().body(java.util.Map.of("token", token, "user", user));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
    }

    @PostMapping("/request-otp")
    public ResponseEntity<String> requestOtp(@RequestBody EmailRequestDto request) {
        userService.sendOtp(request.getEmail());
        return ResponseEntity.ok("If that email is registered, an OTP has been sent.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordRequestDto request) {
        userService.resetPassword(request);
        return ResponseEntity.ok("Password reset successfully.");
    }
}
