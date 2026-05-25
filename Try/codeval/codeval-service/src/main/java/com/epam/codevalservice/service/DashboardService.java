package com.epam.codevalservice.service;

import com.epam.codevalservice.dto.DashboardResponseDto;

public interface DashboardService {

    /**
     * Assembles the dashboard payload for the authenticated user identified by
     * email.
     * Returns only that user's assigned assessment summaries with attempt history
     * and action-state signals (canStart, canResume, canReview).
     *
     * @param email the authenticated user's email (from SecurityContext)
     * @return user-scoped dashboard response
     */
    DashboardResponseDto getDashboardForUser(String email);
}
