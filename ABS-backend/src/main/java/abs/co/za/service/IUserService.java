package abs.co.za.service;

import abs.co.za.dto.userDto.UserRequestDto;
import abs.co.za.dto.userDto.UserResponseDto;

import java.util.List;

import abs.co.za.dto.userDto.ResetPasswordRequestDto;

public interface IUserService {
    UserResponseDto save(UserRequestDto dto);
    UserResponseDto update(UserRequestDto dto);
    UserResponseDto findById(String id);
    List<UserResponseDto> findAll();
    UserResponseDto findByEmail(String email);
    boolean migratePlainPasswordIfNeeded(String email, String rawPassword);
    void sendOtp(String email);
    void resetPassword(ResetPasswordRequestDto dto);
}
