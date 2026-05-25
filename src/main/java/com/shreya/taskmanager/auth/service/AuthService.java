package com.shreya.taskmanager.auth.service;

import com.shreya.taskmanager.auth.dto.AuthResponseDto;
import com.shreya.taskmanager.auth.dto.LoginRequestDto;
import com.shreya.taskmanager.auth.dto.RegisterRequestDto;

public interface AuthService {

    AuthResponseDto register(RegisterRequestDto registerRequestDto);
    AuthResponseDto login(LoginRequestDto loginRequestDto);
}
