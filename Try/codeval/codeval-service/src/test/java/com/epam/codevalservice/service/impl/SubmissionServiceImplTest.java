package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.dto.PagedResponse;
import com.epam.codevalservice.dto.SubmissionRequest;
import com.epam.codevalservice.dto.SubmissionResponse;
import com.epam.codevalservice.exception.ResourceNotFoundException;
import com.epam.codevalservice.model.Submission;
import com.epam.codevalservice.model.SubmissionStatus;
import com.epam.codevalservice.repository.SubmissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceImplTest {

    @Mock
    private SubmissionRepository submissionRepository;

    @InjectMocks
    private SubmissionServiceImpl submissionService;

    @Test
    void createSubmission_validInput_returnsExpected() {
        SubmissionRequest request = new SubmissionRequest(
                "java", "class Main {}\n", null, "user-1", Map.of("challengeId", "challenge-1"));

        when(submissionRepository.save(any(Submission.class))).thenAnswer(invocation -> {
            Submission saved = invocation.getArgument(0);
            saved.setCreatedAt(LocalDateTime.now());
            saved.setUpdatedAt(LocalDateTime.now());
            return saved;
        });

        SubmissionResponse response = submissionService.createSubmission(request);

        assertNotNull(response);
        assertEquals("user-1", response.userId());
        assertEquals("java", response.language());
        assertEquals(SubmissionStatus.QUEUED, response.status());
        assertEquals(32, response.codeHash().length());
        assertTrue(response.submissionId().startsWith("sub-"));
        assertEquals("/api/v1/submissions/" + response.submissionId(), response.statusUrl());
        verify(submissionRepository, times(1)).save(argThat(saved ->
                "challenge-1".equals(saved.getChallengeId())
                        && "{\"challengeId\":\"challenge-1\"}".equals(saved.getSubmissionMetadata())));
    }

    @Test
    void createSubmission_invalidInput_throwsException() {
        assertThrows(NullPointerException.class, () -> submissionService.createSubmission(null));
        verifyNoInteractions(submissionRepository);
    }

    @Test
    void getSubmission_validInput_returnsExpected() {
        Submission submission = Submission.builder()
                .id("sub-1")
                .userId("user-1")
                .language("java")
                .code("class Main {}")
                .codeHash("abcabcabcabcabcabcabcabcabcabcab")
                .status(SubmissionStatus.COMPLETED)
                .build();

        when(submissionRepository.findByIdAndDeletedFalse("sub-1"))
                .thenReturn(Optional.of(submission));

        SubmissionResponse response = submissionService.getSubmission("sub-1");

        assertNotNull(response);
        assertEquals("sub-1", response.submissionId());
        assertEquals(SubmissionStatus.COMPLETED, response.status());
        verify(submissionRepository, times(1)).findByIdAndDeletedFalse("sub-1");
    }

    @Test
    void getSubmission_entityNotFound_throwsException() {
        when(submissionRepository.findByIdAndDeletedFalse("missing"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> submissionService.getSubmission("missing"));
        verify(submissionRepository, times(1)).findByIdAndDeletedFalse("missing");
    }

    @Test
    void getSubmission_invalidInput_throwsException() {
        when(submissionRepository.findByIdAndDeletedFalse(null)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> submissionService.getSubmission(null));
        verify(submissionRepository, times(1)).findByIdAndDeletedFalse(null);
    }

    @Test
    void listSubmissions_validInput_returnsExpected() {
        Submission submission = Submission.builder()
                .id("sub-1")
                .userId("user-1")
                .language("java")
                .code("class Main {}")
                .codeHash("abcabcabcabcabcabcabcabcabcabcab")
                .status(SubmissionStatus.QUEUED)
                .build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Submission> page = new PageImpl<>(List.of(submission), pageable, 1);

        when(submissionRepository.findAllByFilters("user-1", SubmissionStatus.QUEUED, pageable))
                .thenReturn(page);

        PagedResponse<SubmissionResponse> response = submissionService
                .listSubmissions("user-1", SubmissionStatus.QUEUED, pageable);

        assertNotNull(response);
        assertEquals(1, response.content().size());
        assertEquals(1, response.totalElements());
        verify(submissionRepository, times(1))
                .findAllByFilters("user-1", SubmissionStatus.QUEUED, pageable);
    }

    @Test
    void listSubmissions_entityNotFound_throwsException() {
        Pageable pageable = PageRequest.of(0, 10);
        when(submissionRepository.findAllByFilters(any(), any(), any(Pageable.class)))
                .thenThrow(new ResourceNotFoundException("No submissions"));

        assertThrows(ResourceNotFoundException.class,
                () -> submissionService.listSubmissions("user-1", SubmissionStatus.QUEUED, pageable));
        verify(submissionRepository, times(1))
                .findAllByFilters("user-1", SubmissionStatus.QUEUED, pageable);    }

    @Test
    void listSubmissions_invalidInput_throwsException() {
        when(submissionRepository.findAllByFilters("user-1", SubmissionStatus.QUEUED, null))
                .thenThrow(new IllegalArgumentException("Pageable must not be null"));

        assertThrows(IllegalArgumentException.class,
                () -> submissionService.listSubmissions("user-1", SubmissionStatus.QUEUED, null));
        verify(submissionRepository, times(1))
                .findAllByFilters("user-1", SubmissionStatus.QUEUED, null);
    }

    @Test
    void deleteSubmission_validInput_returnsExpected() {
        Submission submission = Submission.builder()
                .id("sub-1")
                .deleted(false)
                .build();

        when(submissionRepository.findByIdAndDeletedFalse("sub-1"))
                .thenReturn(Optional.of(submission));

        submissionService.deleteSubmission("sub-1");

        assertTrue(submission.isDeleted());
        verify(submissionRepository, times(1)).findByIdAndDeletedFalse("sub-1");
        verify(submissionRepository, times(1)).save(submission);
    }

    @Test
    void deleteSubmission_entityNotFound_throwsException() {
        when(submissionRepository.findByIdAndDeletedFalse("missing"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> submissionService.deleteSubmission("missing"));
        verify(submissionRepository, times(1)).findByIdAndDeletedFalse("missing");
    }

    @Test
    void deleteSubmission_invalidInput_throwsException() {
        when(submissionRepository.findByIdAndDeletedFalse(null)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> submissionService.deleteSubmission(null));
        verify(submissionRepository, times(1)).findByIdAndDeletedFalse(null);
    }
}
