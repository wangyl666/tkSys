package com.questionbank.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class ExamPaperDTO {
    private Long id;
    
    @NotBlank(message = "试卷标题不能为空")
    private String title;
    
    private String description;
    
    private Long subjectId;
    
    private List<Long> questionTypeIds;
    
    private Integer totalScore;
    
    private Integer duration;
    
    private Integer passScore;
    
    private Integer status;
    
    private List<Long> questionIds;
    
    private List<Integer> questionScores;
}
