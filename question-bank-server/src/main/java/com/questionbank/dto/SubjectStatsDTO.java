package com.questionbank.dto;

import lombok.Data;

@Data
public class SubjectStatsDTO {
    private Long subjectId;
    private String subjectName;
    private Long totalCount;
    private Long correctCount;
    private Long wrongCount;
    private Double accuracyRate;
}
