package com.questionbank.service;

import com.questionbank.dto.UserStatsDTO;

public interface UserStatsService {

    UserStatsDTO getUserStats(Long userId);
}
