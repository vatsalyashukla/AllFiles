package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.dto.DashboardAssessmentSummaryDto;
import com.epam.codevalservice.dto.DashboardResponseDto;
import com.epam.codevalservice.model.AssessmentAssignment;
import com.epam.codevalservice.model.AssignmentStatus;
import com.epam.codevalservice.model.AttemptRecord;
import com.epam.codevalservice.model.User;
import com.epam.codevalservice.repository.AssessmentAssignmentRepository;
import com.epam.codevalservice.repository.AttemptRecordRepository;
import com.epam.codevalservice.repository.UserRepository;
import com.epam.codevalservice.service.DashboardService;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final UserRepository userRepository;
    private final AssessmentAssignmentRepository assignmentRepository;
    private final AttemptRecordRepository attemptRecordRepository;

    public DashboardServiceImpl(
            UserRepository userRepository,
            AssessmentAssignmentRepository assignmentRepository,
            AttemptRecordRepository attemptRecordRepository) {
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
        this.attemptRecordRepository = attemptRecordRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public DashboardResponseDto getDashboardForUser(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Authenticated user not found"));

        List<AssessmentAssignment> assignments = assignmentRepository.findByUserId(user.getId());

        List<AttemptRecord> allAttempts =
                attemptRecordRepository.findByUserIdOrderByStartedAtDesc(user.getId());
        Map<String, List<AttemptRecord>> attemptsByAssessment = allAttempts.stream()
                .collect(Collectors.groupingBy(a -> String.valueOf(a.getAssessmentId())));

        List<DashboardAssessmentSummaryDto> summaries = assignments.stream()
                .map(assignment -> buildSummary(assignment,
                        attemptsByAssessment.getOrDefault(
                                assignment.getAssessment().getId(), List.of())))
                .toList();

        return new DashboardResponseDto(summaries);
    }

    private DashboardAssessmentSummaryDto buildSummary(AssessmentAssignment assignment,
            List<AttemptRecord> attempts) {
                String assessmentId = assignment.getAssessment().getId();

        int attemptCount = attempts.size();

        AttemptRecord mostRecent = attempts.isEmpty() ? null : attempts.get(0);

        Instant lastAttemptTime = mostRecent != null ? mostRecent.getStartedAt() : null;

        Integer lastScore = attempts.stream()
                .filter(a -> a.getCompletedAt() != null)
                .max(Comparator.comparing(AttemptRecord::getCompletedAt))
                .map(AttemptRecord::getScore)
                .orElse(null);

        boolean hasActiveAttempt = attempts.stream().anyMatch(a -> a.getCompletedAt() == null);
        boolean hasCompletedAttempt = attempts.stream().anyMatch(a -> a.getCompletedAt() != null);
        boolean isExpired = assignment.getStatus() == AssignmentStatus.EXPIRED;

        boolean canStart = !isExpired && !hasActiveAttempt && attempts.isEmpty();
        boolean canResume = !isExpired && hasActiveAttempt;
        boolean canReview = hasCompletedAttempt;

        return new DashboardAssessmentSummaryDto(
                assessmentId,
                assignment.getAssessment().getTitle(),
                assignment.getStatus().name(),
                assignment.getAssignedAt(),
                assignment.getDueAt(),
                assignment.getAssessment().getDurationMinutes(),
                attemptCount,
                lastAttemptTime,
                lastScore,
                canStart,
                canResume,
                canReview);
    }
}