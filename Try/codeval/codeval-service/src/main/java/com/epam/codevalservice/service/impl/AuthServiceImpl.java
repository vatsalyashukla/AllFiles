package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.dto.AuthResponseDto;
import com.epam.codevalservice.dto.LoginRequestDto;
import com.epam.codevalservice.dto.SignupRequestDto;
import com.epam.codevalservice.model.User;
import com.epam.codevalservice.model.UserRole;
import com.epam.codevalservice.repository.UserRepository;
import com.epam.codevalservice.service.AuthService;
import com.epam.codevalservice.service.JwtService;
import com.epam.codevalservice.validator.EmailValidator;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailValidator emailValidator;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            EmailValidator emailValidator
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.emailValidator = emailValidator;
    }

    @Override
    public AuthResponseDto signup(SignupRequestDto request) {
        String email = emailValidator.normalizeAndValidate(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(UserRole.USER);
        User saved = userRepository.save(user);

        String token = jwtService.generateToken(saved.getId(), saved.getEmail(), saved.getRole().name());
        return new AuthResponseDto(token, jwtService.getExpirationSeconds(), saved.getRole().name(), saved.getEmail());
    }

    @Override
    public AuthResponseDto login(LoginRequestDto request) {
        String email = emailValidator.normalizeAndValidate(request.email());
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
            User user = userRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
            String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());
            return new AuthResponseDto(token, jwtService.getExpirationSeconds(), user.getRole().name(), user.getEmail());
        } catch (BadCredentialsException ex) {
            throw new IllegalArgumentException("Invalid credentials", ex);
        }
    }


}
