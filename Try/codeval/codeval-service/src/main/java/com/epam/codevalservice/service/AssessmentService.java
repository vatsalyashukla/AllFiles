package com.epam.codevalservice.service;

import com.epam.codevalservice.dto.AssessmentRequest;
import com.epam.codevalservice.dto.AssessmentResponse;
import com.epam.codevalservice.dto.PagedResponse;
import com.epam.codevalservice.model.AssessmentTemplate;
import com.epam.codevalservice.model.Difficulty;
import org.springframework.data.domain.Pageable;

public interface AssessmentService {

    AssessmentResponse createAssessment(AssessmentRequest request);

    AssessmentResponse getAssessment(String assessmentId);

    AssessmentResponse updateAssessment(String assessmentId, AssessmentRequest request);

    void deleteAssessment(String assessmentId);

    PagedResponse<AssessmentResponse> listAssessments(
            Difficulty difficulty, AssessmentTemplate template, Pageable pageable);
}
