package com.epam.codevalservice.service;

import com.epam.codevalservice.dto.ProfileResponseDto;

public interface ProfileService {

    ProfileResponseDto getProfile(String email);
}
