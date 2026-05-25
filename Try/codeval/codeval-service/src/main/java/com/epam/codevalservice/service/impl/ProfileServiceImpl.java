package com.epam.codevalservice.service.impl;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.epam.codevalservice.dto.ProfileResponseDto;
import com.epam.codevalservice.repository.UserRepository;
import com.epam.codevalservice.service.ProfileService;

@Service
@Transactional(readOnly = true)
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;

    public ProfileServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public ProfileResponseDto getProfile(String email) {
        var user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new ProfileResponseDto(user.getId(), user.getEmail(), user.getRole().name());
    }
}
