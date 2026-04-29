package com.questionbank.dto;

import lombok.Data;

@Data
public class UserStatsDTO {
    private Long totalQuestions;
    private Long correctCount;
    private Long wrongCount;
    private Double accuracyRate;
    private Long totalPractices;
    private Long examCount;
    private Double avgScore;
}
