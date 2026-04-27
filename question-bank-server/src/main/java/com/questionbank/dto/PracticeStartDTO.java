package com.questionbank.dto;

import lombok.Data;
import java.util.List;

@Data
public class PracticeStartDTO {
    private String practiceType;
    private Long examPaperId;
    private Long subjectId;
    private Long questionTypeId;
    private Integer questionCount;
}
