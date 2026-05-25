package com.epam.codevalservice.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import com.epam.codevalservice.dto.ProfileResponseDto;
import com.epam.codevalservice.service.ProfileService;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProfileController unit tests")
class ProfileControllerTest {

    @Mock
    private ProfileService profileService;

    @Mock
    private Authentication authentication;

    private ProfileController profileController;

    @BeforeEach
    void setUp() {
        profileController = new ProfileController(profileService);
    }

    @Test
    @DisplayName("Returns 200 with profile body for authenticated user")
    void getProfileValidAuthenticationReturnsOkWithProfile() {
        String email = "user@epam.com";
        ProfileResponseDto dto = new ProfileResponseDto(1L, email, "USER");
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn(email);
        when(profileService.getProfile(email)).thenReturn(dto);

        ResponseEntity<ProfileResponseDto> result = profileController.getProfile(authentication);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1L, result.getBody().id());
        assertEquals(email, result.getBody().email());
        assertEquals("USER", result.getBody().role());
        verify(profileService).getProfile(email);
    }

    @Test
    @DisplayName("Returns 401 when authentication is null")
    void getProfileNullAuthenticationReturnsUnauthorized() {
        ResponseEntity<ProfileResponseDto> result = profileController.getProfile(null);

        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
        verifyNoInteractions(profileService);
    }

    @Test
    @DisplayName("Returns 401 when authentication is present but not authenticated")
    void getProfileNotAuthenticatedReturnsUnauthorized() {
        when(authentication.isAuthenticated()).thenReturn(false);

        ResponseEntity<ProfileResponseDto> result = profileController.getProfile(authentication);

        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
        verifyNoInteractions(profileService);
    }
}
