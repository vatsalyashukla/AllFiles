package com.epam.codevalservice.service;

import com.epam.codevalservice.dto.AssessmentDetailDto;

public interface AssessmentDetailService {

    AssessmentDetailDto getDetail(String assessmentId, String email);
}
