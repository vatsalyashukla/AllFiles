package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.dto.*;
import com.epam.codevalservice.model.Assessment;
import com.epam.codevalservice.model.AssessmentAssignment;
import com.epam.codevalservice.model.AssignmentStatus;
import com.epam.codevalservice.model.AttemptRecord;
import com.epam.codevalservice.model.User;
import com.epam.codevalservice.repository.AssessmentAssignmentRepository;
import com.epam.codevalservice.repository.AttemptRecordRepository;
import com.epam.codevalservice.repository.UserRepository;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DashboardServiceImpl unit tests")
class DashboardServiceImplTest {

        @Mock
        private UserRepository userRepository;

        @Mock
        private AssessmentAssignmentRepository assignmentRepository;

        @Mock
        private AttemptRecordRepository attemptRecordRepository;

        private DashboardServiceImpl dashboardService;

        private User user;
        private Assessment assessment;

        @BeforeEach
        void setUp() {
                dashboardService = new DashboardServiceImpl(userRepository, assignmentRepository,
                                attemptRecordRepository);

                user = new User();
                ReflectionTestUtils.setField(user, "id", 1L);
                user.setEmail("test@epam.com");

                assessment = new Assessment();
                ReflectionTestUtils.setField(assessment, "id", "42");
                assessment.setTitle("Java Fundamentals");
                assessment.setDurationMinutes(60);
        }

        // ---- helpers ----

        private AssessmentAssignment makeAssignment(AssignmentStatus status) {
                AssessmentAssignment a = new AssessmentAssignment();
                a.setUserId(1L);
                a.setAssessment(assessment);
                a.setStatus(status);
                a.setAssignedAt(Instant.parse("2026-04-01T09:00:00Z"));
                a.setDueAt(Instant.parse("2026-05-01T23:59:59Z"));
                return a;
        }

        private AttemptRecord makeAttempt(Instant startedAt, Instant completedAt, Integer score) {
                AttemptRecord r = new AttemptRecord();
                r.setUserId(1L);
                r.setAssessmentId(42L);
                r.setStartedAt(startedAt);
                r.setCompletedAt(completedAt);
                r.setScore(score);
                return r;
        }

        // ---- tests ----

        @Test
        @DisplayName("Throws UsernameNotFoundException when user not found")
        void getDashboardForUser_userNotFound_throwsUsernameNotFound() {
                when(userRepository.findByEmailIgnoreCase("unknown@epam.com")).thenReturn(Optional.empty());

                assertThrows(UsernameNotFoundException.class,
                                () -> dashboardService.getDashboardForUser("unknown@epam.com"));
        }

        @Test
        @DisplayName("Returns empty assessments list when no assignments")
        void getDashboardForUser_noAssignments_returnsEmptyList() {
                when(userRepository.findByEmailIgnoreCase("test@epam.com")).thenReturn(Optional.of(user));
                when(assignmentRepository.findByUserId(1L)).thenReturn(Collections.emptyList());
                when(attemptRecordRepository.findByUserIdOrderByStartedAtDesc(1L))
                                .thenReturn(Collections.emptyList());

                DashboardResponseDto result = dashboardService.getDashboardForUser("test@epam.com");

                assertNotNull(result);
                assertTrue(result.assessments().isEmpty());
        }

        @Test
        @DisplayName("canStart=true when ASSIGNED status and no prior attempts")
        void buildSummary_noAttempts_canStartTrue() {
                AssessmentAssignment assignment = makeAssignment(AssignmentStatus.ASSIGNED);
                when(userRepository.findByEmailIgnoreCase("test@epam.com")).thenReturn(Optional.of(user));
                when(assignmentRepository.findByUserId(1L)).thenReturn(List.of(assignment));
                when(attemptRecordRepository.findByUserIdOrderByStartedAtDesc(1L))
                                .thenReturn(Collections.emptyList());

                DashboardAssessmentSummaryDto summary = dashboardService.getDashboardForUser("test@epam.com")
                                .assessments().get(0);

                assertEquals("42", summary.assessmentId());
                assertEquals("Java Fundamentals", summary.title());
                assertEquals("ASSIGNED", summary.status());
                assertEquals(0, summary.attemptCount());
                assertNull(summary.lastAttemptTime());
                assertNull(summary.lastScore());
                assertTrue(summary.canStart());
                assertFalse(summary.canResume());
                assertFalse(summary.canReview());
        }

        @Test
        @DisplayName("canResume=true when active (incomplete) attempt exists")
        void buildSummary_activeAttempt_canResumeTrue() {
                AssessmentAssignment assignment = makeAssignment(AssignmentStatus.IN_PROGRESS);
                AttemptRecord active = makeAttempt(Instant.parse("2026-04-15T10:00:00Z"), null, null);

                when(userRepository.findByEmailIgnoreCase("test@epam.com")).thenReturn(Optional.of(user));
                when(assignmentRepository.findByUserId(1L)).thenReturn(List.of(assignment));
                when(attemptRecordRepository.findByUserIdOrderByStartedAtDesc(1L))
                                .thenReturn(List.of(active));

                DashboardAssessmentSummaryDto summary = dashboardService.getDashboardForUser("test@epam.com")
                                .assessments().get(0);

                assertEquals(1, summary.attemptCount());
                assertEquals(active.getStartedAt(), summary.lastAttemptTime());
                assertNull(summary.lastScore());
                assertFalse(summary.canStart());
                assertTrue(summary.canResume());
                assertFalse(summary.canReview());
        }

        @Test
        @DisplayName("canReview=true when completed attempt exists")
        void buildSummary_completedAttempt_canReviewTrue() {
                AssessmentAssignment assignment = makeAssignment(AssignmentStatus.COMPLETED);
                Instant started = Instant.parse("2026-04-15T10:00:00Z");
                Instant completed = Instant.parse("2026-04-15T11:00:00Z");
                AttemptRecord done = makeAttempt(started, completed, 85);

                when(userRepository.findByEmailIgnoreCase("test@epam.com")).thenReturn(Optional.of(user));
                when(assignmentRepository.findByUserId(1L)).thenReturn(List.of(assignment));
                when(attemptRecordRepository.findByUserIdOrderByStartedAtDesc(1L))
                                .thenReturn(List.of(done));

                DashboardAssessmentSummaryDto summary = dashboardService.getDashboardForUser("test@epam.com")
                                .assessments().get(0);

                assertEquals(1, summary.attemptCount());
                assertEquals(started, summary.lastAttemptTime());
                assertEquals(85, summary.lastScore());
                assertFalse(summary.canStart());
                assertFalse(summary.canResume());
                assertTrue(summary.canReview());
        }

        @Test
        @DisplayName("EXPIRED: canStart=false and canResume=false even with an active attempt")
        void buildSummary_expiredWithActiveAttempt_canStartFalseCanResumeFalse() {
                AssessmentAssignment assignment = makeAssignment(AssignmentStatus.EXPIRED);
                AttemptRecord active = makeAttempt(Instant.parse("2026-04-15T10:00:00Z"), null, null);

                when(userRepository.findByEmailIgnoreCase("test@epam.com")).thenReturn(Optional.of(user));
                when(assignmentRepository.findByUserId(1L)).thenReturn(List.of(assignment));
                when(attemptRecordRepository.findByUserIdOrderByStartedAtDesc(1L))
                                .thenReturn(List.of(active));

                DashboardAssessmentSummaryDto summary = dashboardService.getDashboardForUser("test@epam.com")
                                .assessments().get(0);

                assertFalse(summary.canStart());
                assertFalse(summary.canResume());
                assertFalse(summary.canReview());
        }

        @Test
        @DisplayName("EXPIRED with no attempts: all action flags false")
        void buildSummary_expiredNoAttempts_allFlagsFalse() {
                AssessmentAssignment assignment = makeAssignment(AssignmentStatus.EXPIRED);

                when(userRepository.findByEmailIgnoreCase("test@epam.com")).thenReturn(Optional.of(user));
                when(assignmentRepository.findByUserId(1L)).thenReturn(List.of(assignment));
                when(attemptRecordRepository.findByUserIdOrderByStartedAtDesc(1L))
                                .thenReturn(Collections.emptyList());

                DashboardAssessmentSummaryDto summary = dashboardService.getDashboardForUser("test@epam.com")
                                .assessments().get(0);

                assertFalse(summary.canStart());
                assertFalse(summary.canResume());
                assertFalse(summary.canReview());
        }

        @Test
        @DisplayName("lastScore is taken from most recently completed attempt (max completedAt)")
        void buildSummary_multipleCompletedAttempts_lastScoreIsFromLatestCompletion() {
                AssessmentAssignment assignment = makeAssignment(AssignmentStatus.COMPLETED);
                AttemptRecord older = makeAttempt(
                                Instant.parse("2026-04-10T10:00:00Z"),
                                Instant.parse("2026-04-10T11:00:00Z"),
                                70);
                AttemptRecord newer = makeAttempt(
                                Instant.parse("2026-04-20T10:00:00Z"),
                                Instant.parse("2026-04-20T11:00:00Z"),
                                90);

                when(userRepository.findByEmailIgnoreCase("test@epam.com")).thenReturn(Optional.of(user));
                when(assignmentRepository.findByUserId(1L)).thenReturn(List.of(assignment));
                // repo returns desc by startedAt: newer first
                when(attemptRecordRepository.findByUserIdOrderByStartedAtDesc(1L))
                                .thenReturn(List.of(newer, older));

                DashboardAssessmentSummaryDto summary = dashboardService.getDashboardForUser("test@epam.com")
                                .assessments().get(0);

                assertEquals(2, summary.attemptCount());
                assertEquals(newer.getStartedAt(), summary.lastAttemptTime());
                assertEquals(90, summary.lastScore()); // max completedAt -> newer
                assertFalse(summary.canStart());
                assertFalse(summary.canResume());
                assertTrue(summary.canReview());
        }

        @Test
        @DisplayName("Active and completed attempts: canResume=true and canReview=true simultaneously")
        void buildSummary_activeAndCompletedAttempts_canResumeAndCanReviewBothTrue() {
                AssessmentAssignment assignment = makeAssignment(AssignmentStatus.IN_PROGRESS);
                AttemptRecord completed = makeAttempt(
                                Instant.parse("2026-04-10T10:00:00Z"),
                                Instant.parse("2026-04-10T11:00:00Z"),
                                75);
                AttemptRecord active = makeAttempt(Instant.parse("2026-04-20T10:00:00Z"), null, null);

                when(userRepository.findByEmailIgnoreCase("test@epam.com")).thenReturn(Optional.of(user));
                when(assignmentRepository.findByUserId(1L)).thenReturn(List.of(assignment));
                when(attemptRecordRepository.findByUserIdOrderByStartedAtDesc(1L))
                                .thenReturn(List.of(active, completed));

                DashboardAssessmentSummaryDto summary = dashboardService.getDashboardForUser("test@epam.com")
                                .assessments().get(0);

                assertEquals(2, summary.attemptCount());
                assertFalse(summary.canStart());
                assertTrue(summary.canResume());
                assertTrue(summary.canReview());
        }

        @Test
        @DisplayName("canStart=false when attempts exist (even if all completed, no active)")
        void buildSummary_completedAttemptNoActive_canStartFalse() {
                AssessmentAssignment assignment = makeAssignment(AssignmentStatus.ASSIGNED);
                AttemptRecord done = makeAttempt(
                                Instant.parse("2026-04-10T10:00:00Z"),
                                Instant.parse("2026-04-10T11:00:00Z"),
                                80);

                when(userRepository.findByEmailIgnoreCase("test@epam.com")).thenReturn(Optional.of(user));
                when(assignmentRepository.findByUserId(1L)).thenReturn(List.of(assignment));
                when(attemptRecordRepository.findByUserIdOrderByStartedAtDesc(1L))
                                .thenReturn(List.of(done));

                DashboardAssessmentSummaryDto summary = dashboardService.getDashboardForUser("test@epam.com")
                                .assessments().get(0);

                assertFalse(summary.canStart());
                assertFalse(summary.canResume());
                assertTrue(summary.canReview());
        }

        @Test
        @DisplayName("Multiple assignments are all included in the response")
        void getDashboardForUser_multipleAssignments_allSummariesReturned() {
                Assessment assessment2 = new Assessment();
                ReflectionTestUtils.setField(assessment2, "id", "99");
                assessment2.setTitle("Spring Boot Advanced");
                assessment2.setDurationMinutes(90);

                AssessmentAssignment assignment1 = makeAssignment(AssignmentStatus.ASSIGNED);
                AssessmentAssignment assignment2 = new AssessmentAssignment();
                assignment2.setUserId(1L);
                assignment2.setAssessment(assessment2);
                assignment2.setStatus(AssignmentStatus.ASSIGNED);
                assignment2.setAssignedAt(Instant.now());

                when(userRepository.findByEmailIgnoreCase("test@epam.com")).thenReturn(Optional.of(user));
                when(assignmentRepository.findByUserId(1L)).thenReturn(List.of(assignment1, assignment2));
                when(attemptRecordRepository.findByUserIdOrderByStartedAtDesc(1L))
                                .thenReturn(Collections.emptyList());

                DashboardResponseDto result = dashboardService.getDashboardForUser("test@epam.com");

                assertEquals(2, result.assessments().size());
                assertEquals("42", result.assessments().get(0).assessmentId());
                assertEquals("99", result.assessments().get(1).assessmentId());
        }

}