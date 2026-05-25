package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.dto.ResultResponse;
import com.epam.codevalservice.exception.ResourceNotFoundException;
import com.epam.codevalservice.model.EvaluationResult;
import com.epam.codevalservice.model.Result;
import com.epam.codevalservice.model.Submission;
import com.epam.codevalservice.model.SubmissionStatus;
import com.epam.codevalservice.repository.ResultRepository;
import com.epam.codevalservice.repository.SubmissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResultServiceImplTest {

    @Mock
    private ResultRepository resultRepository;

    @Mock
    private SubmissionRepository submissionRepository;

    @InjectMocks
    private ResultServiceImpl resultService;

    @Test
    void getResult_validInput_returnsExpected() {
        Submission submission = Submission.builder()
                .id("sub-1")
                .status(SubmissionStatus.COMPLETED)
                .build();
        Result result = Result.builder()
                .submissionId("sub-1")
                .overallResult(EvaluationResult.PASSED)
                .totalExecutionTimeMs(120)
                .memoryUsedMb(64)
                .completedAt(LocalDateTime.now())
                .build();

        when(submissionRepository.findByIdAndDeletedFalse("sub-1")).thenReturn(Optional.of(submission));
        when(resultRepository.findBySubmissionIdAndDeletedFalse("sub-1")).thenReturn(Optional.of(result));

        ResultResponse response = resultService.getResult("sub-1");

        assertNotNull(response);
        assertEquals("sub-1", response.submissionId());
        assertEquals(SubmissionStatus.COMPLETED, response.status());
        assertEquals(EvaluationResult.PASSED, response.overallResult());
        verify(submissionRepository, times(1)).findByIdAndDeletedFalse("sub-1");
        verify(resultRepository, times(1)).findBySubmissionIdAndDeletedFalse("sub-1");
    }

    @Test
    void getResult_entityNotFound_throwsException() {
        when(submissionRepository.findByIdAndDeletedFalse("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> resultService.getResult("missing"));
        verify(submissionRepository, times(1)).findByIdAndDeletedFalse("missing");
    }

    @Test
    void getResult_invalidInput_throwsException() {
        when(submissionRepository.findByIdAndDeletedFalse(null)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> resultService.getResult(null));
        verify(submissionRepository, times(1)).findByIdAndDeletedFalse(null);
    }
}
