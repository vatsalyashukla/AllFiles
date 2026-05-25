package com.epam.codevalservice.controller;

import com.epam.codevalservice.dto.DashboardAssessmentSummaryDto;
import com.epam.codevalservice.dto.DashboardResponseDto;
import com.epam.codevalservice.service.DashboardService;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserDashboardController unit tests")
class UserDashboardControllerTest {

    @Mock
    private DashboardService dashboardService;

    @Mock
    private Authentication authentication;

    private UserDashboardController dashboardController;

    @BeforeEach
    void setUp() {
        dashboardController = new UserDashboardController(dashboardService);
    }

    @Test
    @DisplayName("Returns 401 when authentication is null")
    void getDashboard_nullAuthentication_returnsUnauthorized() {
        ResponseEntity<DashboardResponseDto> result = dashboardController.getDashboard(null);

        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
        assertNull(result.getBody());
        verifyNoInteractions(dashboardService);
    }

    @Test
    @DisplayName("Returns 401 when authentication.isAuthenticated() is false")
    void getDashboard_notAuthenticated_returnsUnauthorized() {
        when(authentication.isAuthenticated()).thenReturn(false);

        ResponseEntity<DashboardResponseDto> result = dashboardController.getDashboard(authentication);

        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
        verifyNoInteractions(dashboardService);
    }

    @Test
    @DisplayName("Returns 200 with empty assessments list for authenticated user with no assignments")
    void getDashboard_authenticatedUser_returnsOkWithEmptyList() {
        String email = "user@epam.com";
        DashboardResponseDto dto = new DashboardResponseDto(Collections.emptyList());
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn(email);
        when(dashboardService.getDashboardForUser(email)).thenReturn(dto);

        ResponseEntity<DashboardResponseDto> result = dashboardController.getDashboard(authentication);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(dto, result.getBody());
        assertTrue(result.getBody().assessments().isEmpty());
        verify(dashboardService).getDashboardForUser(email);
    }

    @Test
    @DisplayName("Returns 200 with non-empty assessment list in body")
    void getDashboard_authenticatedUserWithAssessments_returnsListInBody() {
        String email = "user@epam.com";
        DashboardAssessmentSummaryDto summary = new DashboardAssessmentSummaryDto(
            "1", "Java Basics", "ASSIGNED",
                null, null, 60, 0, null, null, true, false, false);
        DashboardResponseDto dto = new DashboardResponseDto(List.of(summary));
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn(email);
        when(dashboardService.getDashboardForUser(email)).thenReturn(dto);

        ResponseEntity<DashboardResponseDto> result = dashboardController.getDashboard(authentication);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1, result.getBody().assessments().size());
        assertEquals("Java Basics", result.getBody().assessments().get(0).title());
        verify(dashboardService).getDashboardForUser(email);
    }

    @Test
    @DisplayName("Returns 401 when authenticated principal is not found")
    void getDashboard_userNotFound_returnsUnauthorized() {
        String email = "missing@epam.com";
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn(email);
        when(dashboardService.getDashboardForUser(email))
                .thenThrow(new UsernameNotFoundException("Authenticated user not found"));

        ResponseEntity<DashboardResponseDto> result = dashboardController.getDashboard(authentication);

        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
        assertNull(result.getBody());
        verify(dashboardService).getDashboardForUser(email);
    }
}