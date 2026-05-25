package com.epam.codevalservice.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.epam.codevalservice.dto.PagedResponse;
import com.epam.codevalservice.dto.SubmissionRequest;
import com.epam.codevalservice.dto.SubmissionResponse;
import com.epam.codevalservice.exception.ResourceNotFoundException;
import com.epam.codevalservice.model.Submission;
import com.epam.codevalservice.model.SubmissionStatus;
import com.epam.codevalservice.repository.SubmissionRepository;
import com.epam.codevalservice.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final SubmissionRepository submissionRepository;

    @Override
    @Transactional
    public SubmissionResponse createSubmission(SubmissionRequest request) {
        String submissionId = "sub-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        String codeHash = computeHash(request.code());

        Submission submission = Submission.builder()
                .id(submissionId)
                .userId(request.userId())
                .language(request.language())
                .code(request.code())
                .codeHash(codeHash)
                .status(SubmissionStatus.QUEUED)
                .challengeId(request.metadata() != null
                        ? request.metadata().get("challengeId") : null)
                .submissionMetadata(serializeMetadata(request.metadata()))
                .build();

        submission = submissionRepository.save(submission);
        return toResponse(submission);
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissionResponse getSubmission(String submissionId) {
        Submission submission = submissionRepository.findByIdAndDeletedFalse(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Submission not found: " + submissionId));
        return toResponse(submission);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<SubmissionResponse> listSubmissions(
            String userId, SubmissionStatus status, Pageable pageable) {
        Page<Submission> page = submissionRepository.findAllByFilters(userId, status, pageable);
        return new PagedResponse<>(
                page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    @Override
    @Transactional
    public void deleteSubmission(String submissionId) {
        Submission submission = submissionRepository.findByIdAndDeletedFalse(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Submission not found: " + submissionId));
        submission.setDeleted(true);
        submissionRepository.save(submission);
    }

    private SubmissionResponse toResponse(Submission submission) {
        return new SubmissionResponse(
                submission.getId(),
                submission.getUserId(),
                submission.getLanguage(),
                submission.getCodeHash(),
                submission.getStatus(),
                "/api/v1/submissions/" + submission.getId(),
                "/api/v1/results/" + submission.getId(),
                submission.getCreatedAt(),
                submission.getUpdatedAt());
    }

    private String serializeMetadata(Map<String, String> metadata) {
        if (metadata == null || metadata.isEmpty()) {
            return "{}";
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(new TreeMap<>(metadata));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to serialize submission metadata", ex);
        }
    }

    private String computeHash(String code) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(code.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash).substring(0, 32);
        } catch (NoSuchAlgorithmException e) {
            return UUID.randomUUID().toString().replace("-", "");
        }
    }
}
