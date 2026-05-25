package com.epam.codevalservice.service.impl;

import java.util.NoSuchElementException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.epam.codevalservice.dto.AssessmentDetailDto;
import com.epam.codevalservice.model.AssignmentStatus;
import com.epam.codevalservice.repository.AssessmentAssignmentRepository;
import com.epam.codevalservice.repository.AssessmentRepository;
import com.epam.codevalservice.repository.UserRepository;
import com.epam.codevalservice.service.AssessmentDetailService;

@Service
@Transactional(readOnly = true)
public class AssessmentDetailServiceImpl implements AssessmentDetailService {

    private final AssessmentRepository assessmentRepository;
    private final UserRepository userRepository;
    private final AssessmentAssignmentRepository assignmentRepository;

    public AssessmentDetailServiceImpl(AssessmentRepository assessmentRepository,
                                       UserRepository userRepository,
                                       AssessmentAssignmentRepository assignmentRepository) {
        this.assessmentRepository = assessmentRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Override
        public AssessmentDetailDto getDetail(String assessmentId, String email) {
        var user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        var assignment = assignmentRepository.findByUserIdAndAssessmentId(user.getId(), assessmentId)
                .orElseThrow(() -> new AccessDeniedException("Access denied"));

        if (assignment.getStatus() == AssignmentStatus.COMPLETED
                || assignment.getStatus() == AssignmentStatus.EXPIRED) {
            throw new AccessDeniedException("Access denied");
        }

        var assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new NoSuchElementException("Assessment not found"));

        return new AssessmentDetailDto(
                assessment.getId(),
                assessment.getTitle(),
                assessment.getDurationMinutes(),
                assignment.getStatus().name(),
                assignment.getAssignedAt(),
                assignment.getDueAt()
        );
    }
}
