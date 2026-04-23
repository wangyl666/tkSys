package com.questionbank.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class ImportPreviewDTO {
    private Integer totalCount;
    private Map<String, Integer> subjectCounts;
    private Map<String, Integer> typeCounts;
    private List<ImportQuestionDTO> questions;
}
