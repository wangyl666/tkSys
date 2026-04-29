package com.questionbank.dto;

import lombok.Data;
import java.util.List;

@Data
public class UserStatsDTO {
    private Long totalQuestions;
    private Long correctCount;
    private Long wrongCount;
    private Double accuracyRate;
    private Long totalPractices;
    private Long examCount;
    private Double avgScore;
    private List<QuestionTypeStatsDTO> questionTypeStats;
    private List<SubjectStatsDTO> subjectStats;
}
