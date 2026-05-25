package com.epam.codevalservice.controller;

import com.epam.codevalservice.dto.AuthResponseDto;
import com.epam.codevalservice.dto.LoginRequestDto;
import com.epam.codevalservice.dto.SignupRequestDto;
import com.epam.codevalservice.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthController unit tests")
class AuthControllerTest {

    private static final String EMAIL = "john.doe@epam.com";
    private static final String PASSWORD = "password123";
    private static final String TOKEN = "token";
    private static final long EXPIRES_IN = 3600L;
    private static final String ROLE = "USER";

    @Mock
    private AuthService authService;


    private AuthController authController;

    @BeforeEach
    void setUp() {
        authController = new AuthController(authService);
    }

    @Test
    void signupValidRequestReturnsCreated() {

        SignupRequestDto request =
                new SignupRequestDto(EMAIL, PASSWORD);

        AuthResponseDto response =
                new AuthResponseDto(TOKEN, EXPIRES_IN, ROLE, EMAIL);

        when(authService.signup(request)).thenReturn(response);

        ResponseEntity<AuthResponseDto> result =
                authController.signup(request);

        assertAll(
                () -> assertEquals(HttpStatus.CREATED, result.getStatusCode()),
                () -> assertNotNull(result.getBody()),
                () -> assertEquals(EMAIL, result.getBody().email())
        );

        verify(authService).signup(request);
    }

    @Test
    void loginValidRequestReturnsOk() {

        LoginRequestDto request =
                new LoginRequestDto(EMAIL, PASSWORD);

        AuthResponseDto response =
                new AuthResponseDto(TOKEN, EXPIRES_IN, ROLE, EMAIL);

        when(authService.login(request)).thenReturn(response);

        ResponseEntity<AuthResponseDto> result =
                authController.login(request);

        assertAll(
                () -> assertEquals(HttpStatus.OK, result.getStatusCode()),
                () -> assertNotNull(result.getBody()),
                () -> assertEquals(TOKEN, result.getBody().token())
        );

        verify(authService).login(request);
    }
}