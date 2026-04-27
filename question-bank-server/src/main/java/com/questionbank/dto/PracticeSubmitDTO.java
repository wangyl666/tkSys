package com.questionbank.dto;

import lombok.Data;
import java.util.List;

@Data
public class PracticeSubmitDTO {
    private Long practiceRecordId;
    private List<AnswerDTO> answers;
}
