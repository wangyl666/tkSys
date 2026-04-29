package com.questionbank.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class ExamPublishDTO {
    private Long id;
    
    @NotNull(message = "试卷ID不能为空")
    private Long examPaperId;
    
    @NotBlank(message = "考试标题不能为空")
    private String title;
    
    private String description;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    @NotNull(message = "考试时长不能为空")
    private Integer duration;
    
    private Integer status;
}
