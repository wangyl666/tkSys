package com.questionbank.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class StudentExamSubmitDTO {
    @NotNull(message = "考试记录ID不能为空")
    private Long studentExamRecordId;
    
    private List<AnswerDTO> answers;
}
