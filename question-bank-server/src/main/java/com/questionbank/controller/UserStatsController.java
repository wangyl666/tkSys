package com.questionbank.controller;

import com.questionbank.common.Result;
import com.questionbank.dto.UserStatsDTO;
import com.questionbank.service.UserStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user-stats")
public class UserStatsController {

    @Autowired
    private UserStatsService userStatsService;

    @GetMapping("/my-stats")
    public Result<UserStatsDTO> getMyStats() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        UserStatsDTO stats = userStatsService.getUserStats(userId);
        return Result.success(stats);
    }

    private Long getCurrentUserId(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof com.questionbank.entity.User) {
            return ((com.questionbank.entity.User) principal).getId();
        }
        return null;
    }
}
