package com.epam.codevalservice.controller;

import com.epam.codevalservice.config.JwtAuthenticationFilter;
import com.epam.codevalservice.config.SecurityConfig;
import com.epam.codevalservice.service.PasswordRecoveryService;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PasswordRecoveryController.class)
@Import(SecurityConfig.class)
@DisplayName("PasswordRecoveryController WebMvc tests")
class PasswordRecoveryControllerTest {

    private static final String FORGOT_URL = "/api/v1/auth/forgot-password";
    private static final String RESET_URL = "/api/v1/auth/reset-password";
    private static final String GENERIC_MESSAGE = "If the email is registered, a password reset link has been sent.";
    private static final String RESET_SUCCESS = "Password has been reset successfully.";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PasswordRecoveryService passwordRecoveryService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomUserDetailsServiceImpl customUserDetailsService;

    @BeforeEach
    void allowJwtFilterToContinueChain() throws Exception {
        doAnswer(invocation -> {
            ServletRequest request = invocation.getArgument(0);
            ServletResponse response = invocation.getArgument(1);
            FilterChain filterChain = invocation.getArgument(2);
            filterChain.doFilter(request, response);
            return null;
        }).when(jwtAuthenticationFilter)
                .doFilter(any(ServletRequest.class), any(ServletResponse.class), any(FilterChain.class));
    }

    // ====================== forgot-password tests ======================

    @Test
    @DisplayName("POST /forgot-password with valid email returns 200")
    void forgotPassword_validInput_returns200() throws Exception {
        when(passwordRecoveryService.forgotPassword("user@epam.com")).thenReturn(GENERIC_MESSAGE);

        mockMvc.perform(post(FORGOT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "user@epam.com"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(GENERIC_MESSAGE));

        verify(passwordRecoveryService).forgotPassword("user@epam.com");
    }

    @Test
    @DisplayName("POST /forgot-password with blank email returns 400")
    void forgotPassword_blankEmail_returns400() throws Exception {
        mockMvc.perform(post(FORGOT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": ""}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /forgot-password with invalid email format returns 400")
    void forgotPassword_invalidEmailFormat_returns400() throws Exception {
        mockMvc.perform(post(FORGOT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "not-an-email"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /forgot-password when service throws returns 400")
    void forgotPassword_serviceThrows_returns400() throws Exception {
        when(passwordRecoveryService.forgotPassword(anyString()))
                .thenThrow(new IllegalArgumentException("Only EPAM email addresses (@epam.com) are allowed"));

        mockMvc.perform(post(FORGOT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "user@epam.com"}
                                """))
                .andExpect(status().isBadRequest());
    }

    // ====================== reset-password tests ======================

    @Test
    @DisplayName("POST /reset-password with valid input returns 200")
    void resetPassword_validInput_returns200() throws Exception {
        when(passwordRecoveryService.resetPassword("valid-token", "newPassword1"))
                .thenReturn(RESET_SUCCESS);

        mockMvc.perform(post(RESET_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token": "valid-token", "newPassword": "newPassword1"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(RESET_SUCCESS));

        verify(passwordRecoveryService).resetPassword("valid-token", "newPassword1");
    }

    @Test
    @DisplayName("POST /reset-password with blank token returns 400")
    void resetPassword_blankToken_returns400() throws Exception {
        mockMvc.perform(post(RESET_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token": "", "newPassword": "newPassword1"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /reset-password with short password returns 400")
    void resetPassword_shortPassword_returns400() throws Exception {
        mockMvc.perform(post(RESET_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token": "valid-token", "newPassword": "short"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /reset-password when service throws returns 400")
    void resetPassword_serviceThrows_returns400() throws Exception {
        when(passwordRecoveryService.resetPassword(anyString(), anyString()))
                .thenThrow(new IllegalArgumentException("Invalid or expired reset token"));

        mockMvc.perform(post(RESET_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token": "invalid-token", "newPassword": "newPassword1"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
