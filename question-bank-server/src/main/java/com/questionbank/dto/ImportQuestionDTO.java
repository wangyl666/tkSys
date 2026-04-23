package com.questionbank.dto;

import lombok.Data;

@Data
public class ImportQuestionDTO {
    private String subjectName;
    private String questionTypeName;
    private String content;
    private String options;
    private String correctAnswer;
    private String analysis;
}
