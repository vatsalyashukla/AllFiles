package com.epam.codevalservice.config;

import com.epam.codevalservice.controller.AuthController;
import com.epam.codevalservice.dto.AuthResponseDto;
import com.epam.codevalservice.service.AuthService;
import com.epam.codevalservice.service.impl.CustomUserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@Import(SecurityConfig.class)
@DisplayName("Security configuration route authorization tests")
class SecurityConfigAuthorizationTest {

    private static final String USER_EMAIL = "user@epam.com";
    private static final String USER_ROLE = "USER";

    private static final String SIGNUP_URL =
            "/api/v1/auth/signup";

    private static final String LOGIN_URL =
            "/api/v1/auth/login";


    private static final String REQUEST_BODY = """
            {
              "email":"user@epam.com",
              "password":"Password@123"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomUserDetailsServiceImpl customUserDetailsService;

    @MockitoBean
    private AuthService authService;

    @BeforeEach
    void allowJwtFilterToContinueChain() throws Exception {

        doAnswer(invocation -> {
            ServletRequest request = invocation.getArgument(0);
            ServletResponse response = invocation.getArgument(1);
            FilterChain filterChain = invocation.getArgument(2);

            filterChain.doFilter(request, response);

            return null;
        }).when(jwtAuthenticationFilter)
                .doFilter(
                        any(ServletRequest.class),
                        any(ServletResponse.class),
                        any(FilterChain.class)
                );

        when(authService.signup(any()))
                .thenReturn(
                        new AuthResponseDto(
                                "signup-token",
                                3600L,
                                USER_ROLE,
                                USER_EMAIL
                        )
                );

        when(authService.login(any()))
                .thenReturn(
                        new AuthResponseDto(
                                "login-token",
                                3600L,
                                USER_ROLE,
                                USER_EMAIL
                        )
                );
    }

    @Test
    void signupRouteWithoutAuthenticationReturnsCreated()
            throws Exception {

        mockMvc.perform(
                        post(SIGNUP_URL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(REQUEST_BODY)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email")
                        .value(USER_EMAIL));
    }

    @Test
    void loginRouteWithoutAuthenticationReturnsOk()
            throws Exception {

        mockMvc.perform(
                        post(LOGIN_URL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(REQUEST_BODY)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email")
                        .value(USER_EMAIL));
    }
}