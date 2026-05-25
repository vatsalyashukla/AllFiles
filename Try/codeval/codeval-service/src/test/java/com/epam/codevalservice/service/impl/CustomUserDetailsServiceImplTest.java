package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.model.User;
import com.epam.codevalservice.model.UserRole;
import com.epam.codevalservice.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomUserDetailsServiceImpl unit tests")
class CustomUserDetailsServiceImplTest {

    private static final String EMAIL =
            "john.doe@epam.com";

    private static final String MISSING_EMAIL =
            "missing@epam.com";

    private static final String HASHED_PASSWORD =
            "hashed-password";

    private static final String ROLE_ADMIN =
            "ROLE_ADMIN";

    @Mock
    private UserRepository userRepository;

    @Test
    void loadUserByUsernameExistingUserReturnsUserDetails() {

        CustomUserDetailsServiceImpl service =
                new CustomUserDetailsServiceImpl(userRepository);

        User user = new User();

        user.setEmail(EMAIL);
        user.setPasswordHash(HASHED_PASSWORD);
        user.setRole(UserRole.ADMIN);

        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(user));

        UserDetails userDetails =
                service.loadUserByUsername(EMAIL);

        assertEquals(
                EMAIL,
                userDetails.getUsername()
        );

        assertEquals(
                HASHED_PASSWORD,
                userDetails.getPassword()
        );

        assertEquals(
                ROLE_ADMIN,
                userDetails.getAuthorities()
                        .iterator()
                        .next()
                        .getAuthority()
        );
    }

    @Test
    void loadUserByUsernameMissingUserThrowsUsernameNotFoundException() {

        CustomUserDetailsServiceImpl service =
                new CustomUserDetailsServiceImpl(userRepository);

        when(userRepository.findByEmailIgnoreCase(MISSING_EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> service.loadUserByUsername(MISSING_EMAIL)
        );
    }
}