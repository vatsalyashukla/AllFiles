package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.dto.ResultResponse;
import com.epam.codevalservice.exception.ResourceNotFoundException;
import com.epam.codevalservice.model.Result;
import com.epam.codevalservice.model.Submission;
import com.epam.codevalservice.repository.ResultRepository;
import com.epam.codevalservice.repository.SubmissionRepository;
import com.epam.codevalservice.service.ResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResultServiceImpl implements ResultService {

    private final ResultRepository resultRepository;
    private final SubmissionRepository submissionRepository;

    @Override
    @Transactional(readOnly = true)
    public ResultResponse getResult(String submissionId) {
        Submission submission = submissionRepository.findByIdAndDeletedFalse(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Submission not found: " + submissionId));

        Result result = resultRepository.findBySubmissionIdAndDeletedFalse(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Result not yet available for submission: " + submissionId));

        return new ResultResponse(
                result.getSubmissionId(),
                submission.getStatus(),
                result.getOverallResult(),
                List.of(),
                result.getTotalExecutionTimeMs(),
                result.getMemoryUsedMb(),
                result.getCompletedAt());
    }
}
