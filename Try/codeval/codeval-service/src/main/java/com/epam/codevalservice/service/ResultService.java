package com.epam.codevalservice.service;

import com.epam.codevalservice.dto.ResultResponse;

public interface ResultService {

    ResultResponse getResult(String submissionId);
}
