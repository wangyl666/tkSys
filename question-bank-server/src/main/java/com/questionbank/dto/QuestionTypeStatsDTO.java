package com.questionbank.dto;

import lombok.Data;

@Data
public class QuestionTypeStatsDTO {
    private Long questionTypeId;
    private String questionTypeName;
    private String questionTypeCode;
    private Long totalCount;
    private Long correctCount;
    private Long wrongCount;
    private Double accuracyRate;
}
