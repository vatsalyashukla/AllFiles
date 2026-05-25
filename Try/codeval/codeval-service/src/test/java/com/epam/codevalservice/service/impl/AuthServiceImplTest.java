package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.dto.AuthResponseDto;
import com.epam.codevalservice.dto.LoginRequestDto;
import com.epam.codevalservice.dto.SignupRequestDto;
import com.epam.codevalservice.model.User;
import com.epam.codevalservice.model.UserRole;
import com.epam.codevalservice.repository.UserRepository;
import com.epam.codevalservice.service.JwtService;
import com.epam.codevalservice.validator.EmailValidator;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Auth Service - Security Validation Tests")
class AuthServiceImplTest {

    private static final String EPAM_EMAIL =
            "john.doe@epam.com";

    private static final String UPPERCASE_EPAM_EMAIL =
            "JOHN.DOE@EPAM.COM";

    private static final String TEST_EMAIL =
            "test@epam.com";

    private static final String NONEXISTENT_EMAIL =
            "nonexistent@epam.com";

    private static final String INVALID_EMAIL =
            "invalid@gmail.com";

    private static final String HACKER_EMAIL =
            "hacker@gmail.com";

    private static final String EMAIL_WITH_SPACES =
            "john doe@epam.com";

    private static final String PASSWORD =
            "password123";

    private static final String WRONG_PASSWORD =
            "wrongpassword";

    private static final String TEST_TOKEN =
            "test-token";

    private static final String JWT_TOKEN =
            "jwt-token-12345";

    private static final String ROLE_USER =
            "USER";

    private static final String INVALID_CREDENTIALS =
            "Invalid credentials";

    private static final String EPAM_ONLY_MESSAGE =
            "Only EPAM email addresses (@epam.com) are allowed";

    private static final Long USER_ID = 1L;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private EmailValidator emailValidator;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {

        authService = new AuthServiceImpl(
                userRepository,
                passwordEncoder,
                authenticationManager,
                jwtService,
                emailValidator
        );
    }

    @Test
    @DisplayName("Should only allow @epam.com email for signup")
    void testSignupWithEpamEmailOnly() {

        SignupRequestDto request =
                new SignupRequestDto(EPAM_EMAIL, PASSWORD);

        User savedUser = new User();

        ReflectionTestUtils.setField(savedUser, "id", USER_ID);

        savedUser.setEmail(EPAM_EMAIL);
        savedUser.setRole(UserRole.USER);

        when(emailValidator.normalizeAndValidate(EPAM_EMAIL))
                .thenReturn(EPAM_EMAIL);

        when(userRepository.existsByEmailIgnoreCase(EPAM_EMAIL))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        when(jwtService.generateToken(USER_ID,
                EPAM_EMAIL,
                ROLE_USER))
                .thenReturn(TEST_TOKEN);

        when(jwtService.getExpirationSeconds())
                .thenReturn(3600L);

        AuthResponseDto response =
                authService.signup(request);

        assertNotNull(response);

        assertEquals(
                EPAM_EMAIL,
                response.email()
        );

        verify(userRepository)
                .save(any(User.class));
    }

    @Test
    @DisplayName("Should reject signup with non-EPAM email")
    void testSignupWithNonEpamEmailRejected() {

        SignupRequestDto request =
                new SignupRequestDto(INVALID_EMAIL, PASSWORD);

        when(emailValidator.normalizeAndValidate(INVALID_EMAIL))
                .thenThrow(
                        new IllegalArgumentException(
                                EPAM_ONLY_MESSAGE
                        )
                );

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> authService.signup(request),
                        "Should reject non-EPAM email"
                );

        assertTrue(
                exception.getMessage().contains("@epam.com"),
                "Error message should mention @epam.com requirement"
        );
    }

    @Test
    @DisplayName("Should reject duplicate email registration")
    void testSignupWithDuplicateEmail() {

        SignupRequestDto request =
                new SignupRequestDto(EPAM_EMAIL, PASSWORD);

        when(emailValidator.normalizeAndValidate(EPAM_EMAIL))
                .thenReturn(EPAM_EMAIL);

        when(userRepository.existsByEmailIgnoreCase(EPAM_EMAIL))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.signup(request),
                "Should reject duplicate email"
        );
    }

    @Test
    @DisplayName("Should normalize email to lowercase during signup")
    void testSignupEmailNormalizedToLowercase() {

        SignupRequestDto request =
                new SignupRequestDto(
                        UPPERCASE_EPAM_EMAIL,
                        PASSWORD
                );

        User savedUser = new User();

        ReflectionTestUtils.setField(savedUser, "id", USER_ID);

        savedUser.setEmail(EPAM_EMAIL);
        savedUser.setRole(UserRole.USER);

        when(emailValidator.normalizeAndValidate(
                UPPERCASE_EPAM_EMAIL))
                .thenReturn(EPAM_EMAIL);

        when(userRepository.existsByEmailIgnoreCase(EPAM_EMAIL))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        when(jwtService.generateToken(
                USER_ID,
                EPAM_EMAIL,
                ROLE_USER))
                .thenReturn(TEST_TOKEN);

        when(jwtService.getExpirationSeconds())
                .thenReturn(3600L);

        AuthResponseDto response =
                authService.signup(request);

        assertEquals(
                EPAM_EMAIL,
                response.email()
        );

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository)
                .save(userCaptor.capture());

        assertEquals(
                EPAM_EMAIL,
                userCaptor.getValue().getEmail()
        );
    }

    @Test
    @DisplayName("Should only allow @epam.com email for login")
    void testLoginWithEpamEmailOnly() {

        LoginRequestDto request =
                new LoginRequestDto(EPAM_EMAIL, PASSWORD);

        User user = new User();

        ReflectionTestUtils.setField(user, "id", USER_ID);

        user.setEmail(EPAM_EMAIL);
        user.setRole(UserRole.USER);

        when(emailValidator.normalizeAndValidate(EPAM_EMAIL))
                .thenReturn(EPAM_EMAIL);

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(
                        new UsernamePasswordAuthenticationToken(
                                EPAM_EMAIL,
                                PASSWORD
                        )
                );

        when(userRepository.findByEmailIgnoreCase(EPAM_EMAIL))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken(
                USER_ID,
                EPAM_EMAIL,
                ROLE_USER))
                .thenReturn(TEST_TOKEN);

        when(jwtService.getExpirationSeconds())
                .thenReturn(3600L);

        AuthResponseDto response =
                authService.login(request);

        assertNotNull(response);

        assertEquals(
                EPAM_EMAIL,
                response.email()
        );
    }

    @Test
    @DisplayName("Should reject login with non-EPAM email")
    void testLoginWithNonEpamEmailRejected() {

        LoginRequestDto request =
                new LoginRequestDto(HACKER_EMAIL, PASSWORD);

        when(emailValidator.normalizeAndValidate(HACKER_EMAIL))
                .thenThrow(
                        new IllegalArgumentException(
                                EPAM_ONLY_MESSAGE
                        )
                );

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> authService.login(request),
                        "Should reject non-EPAM email"
                );

        assertTrue(
                exception.getMessage().contains("@epam.com"),
                "Error message should mention @epam.com requirement"
        );
    }

    @Test
    @DisplayName("Should reject login with invalid credentials")
    void testLoginWithInvalidCredentials() {

        LoginRequestDto request =
                new LoginRequestDto(
                        EPAM_EMAIL,
                        WRONG_PASSWORD
                );

        when(emailValidator.normalizeAndValidate(EPAM_EMAIL))
                .thenReturn(EPAM_EMAIL);

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(
                        new BadCredentialsException(
                                INVALID_CREDENTIALS
                        )
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(request),
                "Should reject invalid credentials"
        );
    }

    @Test
    @DisplayName("Should reject email with empty/null format")
    void testSignupWithEmptyEmail() {

        SignupRequestDto request =
                new SignupRequestDto("", PASSWORD);

        when(emailValidator.normalizeAndValidate(""))
                .thenThrow(
                        new IllegalArgumentException(
                                EPAM_ONLY_MESSAGE
                        )
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.signup(request),
                "Should reject empty email"
        );
    }

    @Test
    @DisplayName("Should reject email with spaces")
    void testSignupWithEmailContainingSpaces() {

        SignupRequestDto request =
                new SignupRequestDto(
                        EMAIL_WITH_SPACES,
                        PASSWORD
                );

        when(emailValidator.normalizeAndValidate(
                EMAIL_WITH_SPACES))
                .thenThrow(
                        new IllegalArgumentException(
                                EPAM_ONLY_MESSAGE
                        )
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.signup(request),
                "Should reject email with spaces"
        );
    }

    @Test
    @DisplayName("Should generate JWT token upon successful signup")
    void testSignupGeneratesJwtToken() {

        SignupRequestDto request =
                new SignupRequestDto(TEST_EMAIL, PASSWORD);

        User savedUser = new User();

        ReflectionTestUtils.setField(savedUser, "id", USER_ID);

        savedUser.setEmail(TEST_EMAIL);
        savedUser.setRole(UserRole.USER);

        when(emailValidator.normalizeAndValidate(TEST_EMAIL))
                .thenReturn(TEST_EMAIL);

        when(userRepository.existsByEmailIgnoreCase(TEST_EMAIL))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        when(jwtService.generateToken(
                USER_ID,
                TEST_EMAIL,
                ROLE_USER))
                .thenReturn(JWT_TOKEN);

        when(jwtService.getExpirationSeconds())
                .thenReturn(3600L);

        AuthResponseDto response =
                authService.signup(request);

        assertEquals(
                JWT_TOKEN,
                response.token()
        );

        assertEquals(
                3600L,
                response.expiresIn()
        );

        verify(jwtService).generateToken(
                USER_ID,
                TEST_EMAIL,
                ROLE_USER
        );
    }


    @Test
    @DisplayName("Should reject login with non-existent user after authentication")
    void testLoginWithNonExistentUser() {

        LoginRequestDto request =
                new LoginRequestDto(
                        NONEXISTENT_EMAIL,
                        PASSWORD
                );

        when(emailValidator.normalizeAndValidate(
                NONEXISTENT_EMAIL))
                .thenReturn(NONEXISTENT_EMAIL);

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(
                        new UsernamePasswordAuthenticationToken(
                                NONEXISTENT_EMAIL,
                                PASSWORD
                        )
                );

        when(userRepository.findByEmailIgnoreCase(
                NONEXISTENT_EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(request),
                "Should reject if user not found in database"
        );
    }
}