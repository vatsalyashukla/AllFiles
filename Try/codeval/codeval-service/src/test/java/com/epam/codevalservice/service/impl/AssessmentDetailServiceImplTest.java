package com.epam.codevalservice.service.impl;

import java.time.Instant;
import java.util.NoSuchElementException;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.util.ReflectionTestUtils;

import com.epam.codevalservice.dto.AssessmentDetailDto;
import com.epam.codevalservice.model.Assessment;
import com.epam.codevalservice.model.AssessmentAssignment;
import com.epam.codevalservice.model.AssignmentStatus;
import com.epam.codevalservice.model.User;
import com.epam.codevalservice.model.UserRole;
import com.epam.codevalservice.repository.AssessmentAssignmentRepository;
import com.epam.codevalservice.repository.AssessmentRepository;
import com.epam.codevalservice.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("AssessmentDetailServiceImpl unit tests")
class AssessmentDetailServiceImplTest {

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AssessmentAssignmentRepository assignmentRepository;

    private AssessmentDetailServiceImpl assessmentDetailService;

    private User testUser;
    private Assessment testAssessment;

        private static final String ASSESSMENT_ID = "assessment-42";
    private static final Long USER_ID = 1L;
    private static final String EMAIL = "user@epam.com";

    @BeforeEach
    void setUp() {
        assessmentDetailService = new AssessmentDetailServiceImpl(
                assessmentRepository, userRepository, assignmentRepository);

        testUser = new User();
        ReflectionTestUtils.setField(testUser, "id", USER_ID);
        testUser.setEmail(EMAIL);
        testUser.setRole(UserRole.USER);

        testAssessment = new Assessment();
        ReflectionTestUtils.setField(testAssessment, "id", ASSESSMENT_ID);
        testAssessment.setTitle("Java Fundamentals");
        testAssessment.setDurationMinutes(60);
    }

    private AssessmentAssignment buildAssignment(AssignmentStatus status) {
        AssessmentAssignment assignment = new AssessmentAssignment();
        assignment.setUserId(USER_ID);
        assignment.setAssessment(testAssessment);
        assignment.setStatus(status);
        assignment.setAssignedAt(Instant.parse("2026-05-01T09:00:00Z"));
        assignment.setDueAt(Instant.parse("2026-05-08T09:00:00Z"));
        return assignment;
    }

    @Test
    @DisplayName("Returns AssessmentDetailDto for ASSIGNED status")
    void getDetail_assignedStatus_returnsAssessmentDetailDto() {
        AssessmentAssignment assignment = buildAssignment(AssignmentStatus.ASSIGNED);
        when(assessmentRepository.findById(ASSESSMENT_ID)).thenReturn(Optional.of(testAssessment));
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(testUser));
        when(assignmentRepository.findByUserIdAndAssessmentId(USER_ID, ASSESSMENT_ID))
                .thenReturn(Optional.of(assignment));

        AssessmentDetailDto result = assessmentDetailService.getDetail(ASSESSMENT_ID, EMAIL);

        assertNotNull(result);
        assertEquals(ASSESSMENT_ID, result.id());
        assertEquals("Java Fundamentals", result.title());
        assertEquals(60, result.durationMinutes());
        assertEquals("ASSIGNED", result.assignmentStatus());
        verify(assessmentRepository).findById(ASSESSMENT_ID);
        verify(userRepository).findByEmailIgnoreCase(EMAIL);
        verify(assignmentRepository).findByUserIdAndAssessmentId(USER_ID, ASSESSMENT_ID);
    }

    @Test
    @DisplayName("Returns AssessmentDetailDto for IN_PROGRESS status")
    void getDetail_inProgressStatus_returnsAssessmentDetailDto() {
        AssessmentAssignment assignment = buildAssignment(AssignmentStatus.IN_PROGRESS);
        when(assessmentRepository.findById(ASSESSMENT_ID)).thenReturn(Optional.of(testAssessment));
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(testUser));
        when(assignmentRepository.findByUserIdAndAssessmentId(USER_ID, ASSESSMENT_ID))
                .thenReturn(Optional.of(assignment));

        AssessmentDetailDto result = assessmentDetailService.getDetail(ASSESSMENT_ID, EMAIL);

        assertNotNull(result);
        assertEquals("IN_PROGRESS", result.assignmentStatus());
        verify(assignmentRepository).findByUserIdAndAssessmentId(USER_ID, ASSESSMENT_ID);
    }

    @Test
    @DisplayName("Throws NoSuchElementException when assessment not found")
    void getDetail_assessmentNotFound_throwsNoSuchElementException() {
        String missingId = "missing-assessment";
        AssessmentAssignment assignment = buildAssignment(AssignmentStatus.ASSIGNED);
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(testUser));
        when(assignmentRepository.findByUserIdAndAssessmentId(USER_ID, missingId))
                .thenReturn(Optional.of(assignment));
        when(assessmentRepository.findById(missingId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> assessmentDetailService.getDetail(missingId, EMAIL));
        verify(userRepository).findByEmailIgnoreCase(EMAIL);
        verify(assignmentRepository).findByUserIdAndAssessmentId(USER_ID, missingId);
        verify(assessmentRepository).findById(missingId);
    }

    @Test
    @DisplayName("Throws AccessDeniedException when user has no assignment for the assessment")
    void getDetail_userNotAssigned_throwsAccessDeniedException() {
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(testUser));
        when(assignmentRepository.findByUserIdAndAssessmentId(USER_ID, ASSESSMENT_ID))
                .thenReturn(Optional.empty());

        assertThrows(AccessDeniedException.class,
                () -> assessmentDetailService.getDetail(ASSESSMENT_ID, EMAIL));
        verify(assignmentRepository).findByUserIdAndAssessmentId(USER_ID, ASSESSMENT_ID);
    }

    @Test
    @DisplayName("Throws AccessDeniedException when assignment is COMPLETED")
    void getDetail_completedAssignment_throwsAccessDeniedException() {
        AssessmentAssignment assignment = buildAssignment(AssignmentStatus.COMPLETED);
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(testUser));
        when(assignmentRepository.findByUserIdAndAssessmentId(USER_ID, ASSESSMENT_ID))
                .thenReturn(Optional.of(assignment));

        assertThrows(AccessDeniedException.class,
                () -> assessmentDetailService.getDetail(ASSESSMENT_ID, EMAIL));
    }

    @Test
    @DisplayName("Throws AccessDeniedException when assignment is EXPIRED")
    void getDetail_expiredAssignment_throwsAccessDeniedException() {
        AssessmentAssignment assignment = buildAssignment(AssignmentStatus.EXPIRED);
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(testUser));
        when(assignmentRepository.findByUserIdAndAssessmentId(USER_ID, ASSESSMENT_ID))
                .thenReturn(Optional.of(assignment));

        assertThrows(AccessDeniedException.class,
                () -> assessmentDetailService.getDetail(ASSESSMENT_ID, EMAIL));
    }

    @Test
    @DisplayName("Throws UsernameNotFoundException when user not found by email")
    void getDetail_userNotFound_throwsUsernameNotFoundException() {
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> assessmentDetailService.getDetail(ASSESSMENT_ID, EMAIL));
        verify(userRepository).findByEmailIgnoreCase(EMAIL);
        verifyNoInteractions(assignmentRepository);
    }
}
