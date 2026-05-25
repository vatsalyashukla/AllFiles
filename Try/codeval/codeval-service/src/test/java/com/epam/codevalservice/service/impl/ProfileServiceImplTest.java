package com.epam.codevalservice.service.impl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.util.ReflectionTestUtils;

import com.epam.codevalservice.dto.ProfileResponseDto;
import com.epam.codevalservice.model.User;
import com.epam.codevalservice.model.UserRole;
import com.epam.codevalservice.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProfileServiceImpl unit tests")
class ProfileServiceImplTest {

    @Mock
    private UserRepository userRepository;

    private ProfileServiceImpl profileService;

    @BeforeEach
    void setUp() {
        profileService = new ProfileServiceImpl(userRepository);
    }

    @Test
    @DisplayName("Returns ProfileResponseDto with correct fields for valid email")
    void getProfile_validEmail_returnsProfileResponseDto() {
        String email = "user@epam.com";
        User user = new User();
        ReflectionTestUtils.setField(user, "id", 1L);
        user.setEmail(email);
        user.setRole(UserRole.USER);
        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));

        ProfileResponseDto result = profileService.getProfile(email);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(email, result.email());
        assertEquals("USER", result.role());
        verify(userRepository).findByEmailIgnoreCase(email);
    }

    @Test
    @DisplayName("Throws UsernameNotFoundException when user not found")
    void getProfile_userNotFound_throwsUsernameNotFoundException() {
        String email = "unknown@epam.com";
        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> profileService.getProfile(email));
        verify(userRepository).findByEmailIgnoreCase(email);
    }
}
