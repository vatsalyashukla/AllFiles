package com.epam.codevalservice.config;

import com.epam.codevalservice.model.User;
import com.epam.codevalservice.repository.UserRepository;
import com.epam.codevalservice.service.JwtService;
import com.epam.codevalservice.validator.EmailValidator;
import io.jsonwebtoken.Claims;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("JWT Authentication Filter - Security Tests")
class JwtAuthenticationFilterTest {

    private static final String EPAM_EMAIL =
            "john.doe@epam.com";

    private static final String UPPERCASE_EPAM_EMAIL =
            "JOHN.DOE@EPAM.COM";

    private static final String HACKER_EMAIL =
            "hacker@gmail.com";

    private static final String FAKE_EPAM_EMAIL =
            "attacker@epam.com.fake";

    private static final String EXISTING_EMAIL =
            "existing@epam.com";

    private static final String HASHED_PASSWORD =
            "hashedpassword";

    private static final String ROLE_ADMIN =
            "ADMIN";

    private static final String ROLE_USER =
            "USER";

    private static final String ROLE_SUPERADMIN =
            "SUPERADMIN";

    private static final String ROLE_ADMIN_AUTHORITY =
            "ROLE_ADMIN";

    private static final String ROLE_USER_AUTHORITY =
            "ROLE_USER";

    private static final String EMAIL_CLAIM =
            "email";

    private static final String ROLE_CLAIM =
            "role";

    private static final String INVALID_PREFIX_TOKEN =
            "InvalidPrefix token";

    private static final String VALID_TOKEN =
            "Bearer valid.token.here";

    private static final String INVALID_TOKEN =
            "Bearer invalid.tampered.token";

    private static final String MIXED_CASE_TOKEN =
            "Bearer mixed.case.token";

    private static final String NULL_EMAIL_TOKEN =
            "Bearer token.with.null.email";

    private static final String WITHOUT_ROLE_TOKEN =
            "Bearer token.without.role";

    private static final String FAKE_DOMAIN_TOKEN =
            "Bearer fake.domain.token";

    private static final String UNKNOWN_ROLE_TOKEN =
            "Bearer unknown.role.token";

    private static final String TEST_TOKEN =
            "Bearer test.token.here";

    private static final String ANOTHER_TOKEN =
            "Bearer another.token";

    private static final String INVALID_SIGNATURE_MESSAGE =
            "Invalid token signature";

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailValidator emailValidator;

    private JwtAuthenticationFilter filter;

    @BeforeEach
    void setUp() {

        SecurityContextHolder.clearContext();

        filter = new JwtAuthenticationFilter(
                jwtService,
                userRepository,
                emailValidator
        );
    }

    @Test
    @DisplayName("Should reject request with missing Bearer token")
    void testRequestWithoutBearerToken() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                HttpHeaders.AUTHORIZATION,
                ""
        );

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain =
                new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication()
        );
    }

    @Test
    @DisplayName("Should reject request with malformed Authorization header")
    void testRequestWithMalformedAuthHeader() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                HttpHeaders.AUTHORIZATION,
                INVALID_PREFIX_TOKEN
        );

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain =
                new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication()
        );
    }

    @Test
    @DisplayName("Should reject token with non-EPAM email domain")
    void testRejectTokenWithNonEpamEmail() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                HttpHeaders.AUTHORIZATION,
                TEST_TOKEN
        );

        Claims mockClaims = mock(Claims.class);

        when(mockClaims.get(EMAIL_CLAIM, String.class))
                .thenReturn(HACKER_EMAIL);

        when(jwtService.parseToken("test.token.here"))
                .thenReturn(mockClaims);

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain =
                new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication(),
                "Should not authenticate non-EPAM email"
        );
    }

    @Test
    @DisplayName("Should accept token with valid @epam.com email")
    void testAcceptValidEpamToken() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                HttpHeaders.AUTHORIZATION,
                VALID_TOKEN
        );

        Claims mockClaims = mock(Claims.class);

        when(mockClaims.get(EMAIL_CLAIM, String.class))
                .thenReturn(EPAM_EMAIL);

        when(mockClaims.get(ROLE_CLAIM, String.class))
                .thenReturn(ROLE_ADMIN);

        when(jwtService.parseToken("valid.token.here"))
                .thenReturn(mockClaims);

        User mockUser = new User();

        mockUser.setEmail(EPAM_EMAIL);
        mockUser.setPasswordHash(HASHED_PASSWORD);

        when(userRepository.findByEmailIgnoreCase(EPAM_EMAIL))
                .thenReturn(Optional.of(mockUser));

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain =
                new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNotNull(
                SecurityContextHolder.getContext()
                        .getAuthentication(),
                "Should authenticate valid EPAM token"
        );

        assertEquals(
                EPAM_EMAIL,
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName()
        );

        assertTrue(
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getAuthorities()
                        .stream()
                        .anyMatch(authority ->
                                ROLE_ADMIN_AUTHORITY.equals(
                                        authority.getAuthority()
                                )),
                "Should map ADMIN role claim into Spring Security authority"
        );
    }

    @Test
    @DisplayName("Should reject invalid/tampered token")
    void testRejectInvalidToken() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                HttpHeaders.AUTHORIZATION,
                INVALID_TOKEN
        );

        when(jwtService.parseToken("invalid.tampered.token"))
                .thenThrow(
                        new RuntimeException(
                                INVALID_SIGNATURE_MESSAGE
                        )
                );

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain =
                new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication(),
                "Should not authenticate invalid token"
        );
    }

    @Test
    @DisplayName("Should continue filter chain on missing token")
    void testFilterChainContinuesWithoutToken() {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain =
                new MockFilterChain();

        assertDoesNotThrow(
                () -> filter.doFilter(request, response, chain)
        );
    }

    @Test
    @DisplayName("Should handle token with null email gracefully")
    void testHandleTokenWithNullEmail() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                HttpHeaders.AUTHORIZATION,
                NULL_EMAIL_TOKEN
        );

        Claims mockClaims = mock(Claims.class);

        when(mockClaims.get(EMAIL_CLAIM, String.class))
                .thenReturn(null);

        when(jwtService.parseToken("token.with.null.email"))
                .thenReturn(mockClaims);

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain =
                new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication(),
                "Should not authenticate with null email"
        );
    }

    @Test
    @DisplayName("Should reject token with missing role claim")
    void testHandleTokenWithMissingRole() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                HttpHeaders.AUTHORIZATION,
                WITHOUT_ROLE_TOKEN
        );

        Claims mockClaims = mock(Claims.class);

        when(mockClaims.get(EMAIL_CLAIM, String.class))
                .thenReturn(EPAM_EMAIL);

        when(mockClaims.get(ROLE_CLAIM, String.class))
                .thenReturn(null);

        when(jwtService.parseToken("token.without.role"))
                .thenReturn(mockClaims);

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain =
                new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication(),
                "Should not authenticate without a role claim"
        );
    }

    @Test
    @DisplayName("Should case-insensitively validate @epam.com domain")
    void testCaseInsensitiveEpamValidation() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                HttpHeaders.AUTHORIZATION,
                MIXED_CASE_TOKEN
        );

        Claims mockClaims = mock(Claims.class);

        when(mockClaims.get(EMAIL_CLAIM, String.class))
                .thenReturn(UPPERCASE_EPAM_EMAIL);

        when(mockClaims.get(ROLE_CLAIM, String.class))
                .thenReturn(ROLE_USER);

        when(jwtService.parseToken("mixed.case.token"))
                .thenReturn(mockClaims);

        User mockUser = new User();

        mockUser.setEmail(UPPERCASE_EPAM_EMAIL);
        mockUser.setPasswordHash(HASHED_PASSWORD);

        when(userRepository.findByEmailIgnoreCase(
                UPPERCASE_EPAM_EMAIL))
                .thenReturn(Optional.of(mockUser));

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain =
                new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNotNull(
                SecurityContextHolder.getContext()
                        .getAuthentication(),
                "Should accept @epam.com in any case"
        );

        assertTrue(
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getAuthorities()
                        .stream()
                        .anyMatch(authority ->
                                ROLE_USER_AUTHORITY.equals(
                                        authority.getAuthority()
                                )),
                "Should map USER role claim into Spring Security authority"
        );
    }

    @Test
    @DisplayName("Should skip authentication if already authenticated")
    void testSkipAuthenticationIfAlreadyAuthenticated()
            throws Exception {

        SecurityContextHolder.getContext()
                .setAuthentication(
                        new UsernamePasswordAuthenticationToken(
                                EXISTING_EMAIL,
                                null
                        )
                );

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                HttpHeaders.AUTHORIZATION,
                ANOTHER_TOKEN
        );

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain =
                new MockFilterChain();

        filter.doFilter(request, response, chain);

        var authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        assertNotNull(
                authentication,
                "Authentication should remain set"
        );

        assertEquals(
                EXISTING_EMAIL,
                authentication.getName(),
                "Should maintain existing authentication"
        );
    }

    @Test
    @DisplayName("Should reject emails with .com.invalid suffix")
    void testRejectFakeEpamDomain() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                HttpHeaders.AUTHORIZATION,
                FAKE_DOMAIN_TOKEN
        );

        Claims mockClaims = mock(Claims.class);

        when(mockClaims.get(EMAIL_CLAIM, String.class))
                .thenReturn(FAKE_EPAM_EMAIL);

        when(jwtService.parseToken("fake.domain.token"))
                .thenReturn(mockClaims);

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain =
                new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication(),
                "Should reject fake/spoofed EPAM domain"
        );
    }

    @Test
    @DisplayName("Should reject token with unrecognized role claim")
    void testRejectTokenWithUnknownRole() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                HttpHeaders.AUTHORIZATION,
                UNKNOWN_ROLE_TOKEN
        );

        Claims mockClaims = mock(Claims.class);

        when(mockClaims.get(EMAIL_CLAIM, String.class))
                .thenReturn(EPAM_EMAIL);

        when(mockClaims.get(ROLE_CLAIM, String.class))
                .thenReturn(ROLE_SUPERADMIN);

        when(jwtService.parseToken("unknown.role.token"))
                .thenReturn(mockClaims);

        User mockUser = new User();

        mockUser.setEmail(EPAM_EMAIL);
        mockUser.setPasswordHash(HASHED_PASSWORD);

        when(userRepository.findByEmailIgnoreCase(EPAM_EMAIL))
                .thenReturn(Optional.of(mockUser));

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain =
                new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication(),
                "Should not authenticate with an unrecognized role claim"
        );
    }
}