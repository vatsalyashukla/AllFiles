package com.epam.codevalservice.service;

import com.epam.codevalservice.dto.PagedResponse;
import com.epam.codevalservice.dto.SubmissionRequest;
import com.epam.codevalservice.dto.SubmissionResponse;
import com.epam.codevalservice.model.SubmissionStatus;
import org.springframework.data.domain.Pageable;

public interface SubmissionService {

    SubmissionResponse createSubmission(SubmissionRequest request);

    SubmissionResponse getSubmission(String submissionId);

    PagedResponse<SubmissionResponse> listSubmissions(String userId, SubmissionStatus status, Pageable pageable);

    void deleteSubmission(String submissionId);
}
