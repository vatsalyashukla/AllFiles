package com.epam.codevalservice.service;

import com.epam.codevalservice.dto.AuthResponseDto;
import com.epam.codevalservice.dto.LoginRequestDto;
import com.epam.codevalservice.dto.SignupRequestDto;

public interface AuthService {
    AuthResponseDto signup(SignupRequestDto request);

    AuthResponseDto login(LoginRequestDto request);
}
