package com.questionbank.dto;

import lombok.Data;

@Data
public class QuestionDTO {
    private Long id;
    private Long subjectId;
    private Long questionTypeId;
    private String content;
    private String options;
    private String correctAnswer;
    private String analysis;
    private Integer score;
    private String subjectName;
    private String questionTypeName;
    private String questionTypeCode;
}
